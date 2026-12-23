-- Celenganku — skema Supabase terversi (dokumentasi/audit).
--
-- File ini mencatat skema yang diharapkan aplikasi 1.0 dan yang sudah
-- dibuat di project Supabase Celenganku. File ini TIDAK dijalankan
-- otomatis oleh aplikasi/build; jalankan manual di SQL editor Supabase
-- hanya saat membuat/memulihkan project. Jangan menaruh service_role /
-- secret key di repo atau aplikasi; klien hanya memakai publishable key
-- dan keamanan data dijaga Row Level Security di bawah.
--
-- Prasyarat: Supabase Auth email/password aktif (konfirmasi email boleh
-- aktif). Token asisten asli tidak pernah disimpan: hanya SHA-256 hex
-- UTF-8-nya di celenganku_assistant_tokens.token_hash.

create table if not exists public.celenganku_state (
    user_id    uuid primary key references auth.users (id) on delete cascade,
    data       jsonb not null default '{}'::jsonb,
    version    bigint not null default 1 check (version >= 1),
    updated_at timestamptz not null default now()
);

create table if not exists public.celenganku_assistant_tokens (
    user_id    uuid primary key references auth.users (id) on delete cascade,
    token_hash text not null check (token_hash ~ '^[0-9a-f]{64}$'),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

alter table public.celenganku_state enable row level security;
alter table public.celenganku_assistant_tokens enable row level security;

-- Hak tabel minimal: anon tidak punya akses tabel langsung (asisten
-- hanya lewat RPC di bawah), authenticated dibatasi lagi oleh RLS.
revoke all on public.celenganku_state from anon;
revoke all on public.celenganku_assistant_tokens from anon;
grant select, insert, update on public.celenganku_state to authenticated;
grant select, insert, update, delete
    on public.celenganku_assistant_tokens to authenticated;

-- State: pemilik hanya bisa select/insert/update barisnya sendiri.
-- Sengaja tidak ada policy delete untuk state.
drop policy if exists "celenganku_state_own_select"
    on public.celenganku_state;
create policy "celenganku_state_own_select"
    on public.celenganku_state
    for select to authenticated
    using (auth.uid() = user_id);

drop policy if exists "celenganku_state_own_insert"
    on public.celenganku_state;
create policy "celenganku_state_own_insert"
    on public.celenganku_state
    for insert to authenticated
    with check (auth.uid() = user_id);

drop policy if exists "celenganku_state_own_update"
    on public.celenganku_state;
create policy "celenganku_state_own_update"
    on public.celenganku_state
    for update to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

-- Token asisten: pemilik bisa select/insert/update/delete barisnya
-- sendiri (for all mencakup delete, dipakai tombol Cabut di aplikasi).
drop policy if exists "celenganku_assistant_tokens_own_all"
    on public.celenganku_assistant_tokens;
create policy "celenganku_assistant_tokens_own_all"
    on public.celenganku_assistant_tokens
    for all to authenticated
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

-- RPC asisten: pemegang token asli bisa membaca state akun pemilik
-- token. Pencocokan memakai SHA-256 hex UTF-8 dari token, sama seperti
-- yang dihitung aplikasi saat token dibuat.
create or replace function public.assistant_get_state(p_token text)
returns table (data jsonb, version bigint, updated_at timestamptz)
language sql
security definer
set search_path = ''
as $$
    select s.data, s.version, s.updated_at
    from public.celenganku_assistant_tokens t
    join public.celenganku_state s on s.user_id = t.user_id
    where t.token_hash =
        encode(sha256(convert_to(p_token, 'UTF8')), 'hex');
$$;

-- RPC asisten: menulis state dengan optimistic concurrency.
-- p_expected_version = versi terakhir yang dibaca asisten (0 bila state
-- belum ada); versi naik 1 tiap tulis sukses. Token salah atau versi
-- bentrok melempar exception, tidak menimpa diam-diam.
create or replace function public.assistant_set_state(
    p_token text,
    p_data jsonb,
    p_expected_version bigint
)
returns table (version bigint, updated_at timestamptz)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid;
begin
    select t.user_id into v_user_id
    from public.celenganku_assistant_tokens t
    where t.token_hash =
        encode(sha256(convert_to(p_token, 'UTF8')), 'hex');
    if v_user_id is null then
        raise exception 'token asisten tidak valid'
            using errcode = '28000';
    end if;

    if p_expected_version = 0 then
        return query
        insert into public.celenganku_state (user_id, data, version, updated_at)
        values (v_user_id, p_data, 1, now())
        on conflict (user_id) do nothing
        returning celenganku_state.version, celenganku_state.updated_at;
        if not found then
            raise exception 'konflik versi data'
                using errcode = '40001';
        end if;
        return;
    end if;

    return query
    update public.celenganku_state s
    set data = p_data,
        version = p_expected_version + 1,
        updated_at = now()
    where s.user_id = v_user_id
      and s.version = p_expected_version
    returning s.version, s.updated_at;
    if not found then
        raise exception 'konflik versi data'
            using errcode = '40001';
    end if;
end;
$$;

-- RPC hanya untuk anon/authenticated (asisten tidak login sebagai user);
-- public tidak diberi akses. Keamanan RPC bertumpu pada token acak
-- 32 byte yang hash-nya dicocokkan di atas.
revoke all on function public.assistant_get_state(text) from public;
revoke all on function public.assistant_set_state(text, jsonb, bigint)
    from public;
-- Varian token-di-body lama tidak lagi diberi akses: token hanya
-- lewat header (varian _h di bawah) agar tidak masuk body/log.
revoke all on function public.assistant_get_state(text)
    from anon, authenticated;
revoke all on function public.assistant_set_state(text, jsonb, bigint)
    from anon, authenticated;

-- Varian RPC asisten lewat header (2026-12-23): Muse menyimpan token
-- asisten di Secure Vault dan mengirimnya sebagai header
-- X-Celenganku-Assistant-Token, bukan di body. PostgREST mengekspos
-- header request lewat current_setting('request.headers').
create or replace function public.assistant_get_state_h()
returns table (data jsonb, version bigint, updated_at timestamptz)
language sql
security definer
set search_path = ''
as $$
    select s.data, s.version, s.updated_at
    from public.celenganku_assistant_tokens t
    join public.celenganku_state s on s.user_id = t.user_id
    where t.token_hash = encode(sha256(convert_to(coalesce((current_setting('request.headers', true)::jsonb ->> 'x-celenganku-assistant-token'), ''), 'UTF8')), 'hex');
$$;

create or replace function public.assistant_set_state_h(
    p_data jsonb,
    p_expected_version bigint
)
returns table (version bigint, updated_at timestamptz)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_token text := coalesce((current_setting('request.headers', true)::jsonb ->> 'x-celenganku-assistant-token'), '');
    v_user_id uuid;
begin
    select t.user_id into v_user_id
    from public.celenganku_assistant_tokens t
    where t.token_hash = encode(sha256(convert_to(v_token, 'UTF8')), 'hex');
    if v_user_id is null then
        raise exception 'token asisten tidak valid' using errcode = '28000';
    end if;
    if p_expected_version = 0 then
        return query
        insert into public.celenganku_state (user_id, data, version, updated_at)
        values (v_user_id, p_data, 1, now())
        on conflict (user_id) do nothing
        returning celenganku_state.version, celenganku_state.updated_at;
        if not found then
            raise exception 'konflik versi data' using errcode = '40001';
        end if;
        return;
    end if;
    return query
    update public.celenganku_state s
    set data = p_data,
        version = p_expected_version + 1,
        updated_at = now()
    where s.user_id = v_user_id
      and s.version = p_expected_version
    returning s.version, s.updated_at;
    if not found then
        raise exception 'konflik versi data' using errcode = '40001';
    end if;
end;
$$;

revoke all on function public.assistant_get_state_h() from public;
revoke all on function public.assistant_set_state_h(jsonb, bigint) from public;
grant execute on function public.assistant_get_state_h() to anon, authenticated;
grant execute on function public.assistant_set_state_h(jsonb, bigint) to anon, authenticated;

-- Hapus akun tinggal pencet dari aplikasi (2026-12-23): RPC tanpa
-- parameter, hanya bisa menghapus akun pemanggil sendiri karena
-- targetnya auth.uid() dari JWT terverifikasi, bukan id kiriman
-- klien. Baris state dan token asisten ikut terhapus cascade.
-- Aplikasi memastikan password dulu lewat login ulang sebelum RPC.
create or replace function public.delete_my_account()
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
    if (select auth.uid()) is null then
        raise exception 'belum login' using errcode = '28000';
    end if;
    delete from auth.users where id = (select auth.uid());
end;
$$;

revoke all on function public.delete_my_account() from public, anon;
grant execute on function public.delete_my_account() to authenticated;
