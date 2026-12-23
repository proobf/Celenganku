package id.abin.celenganku;

/** Ikon siluet kiriman Abin, ditanam sebagai data teks (kanal alfa
 *  192x192 terkompresi zlib, lalu Base64) supaya repo publik bisa
 *  dipush sebagai snapshot UTF-8 dan dibuild dari clone bersih tanpa
 *  file biner. Bentuk/tepian alfa sama persis dengan PNG aslinya;
 *  warna hitamnya di-tint mengikuti akun/kategori saat ditampilkan. */
final class IconAssets {
    private IconAssets() {}
    static final int SIZE = 192;

    // ic_bank: alfa zlib 3900 byte
    static final String IC_BANK =
            "eNrtXQt0FNUZvndmNoQkJFHAAAkPIRF8thQMIWDU4qO1KmhbtfgMQni3apUAIo+iR4MIeiqiAQ1ESikKWEC0FBMhaC0qB0Er" +
            "IgQMCQGOvALksbszt/8/O7PZmZ2Znd0skPXMfziHzZ3573z3v9/e+9//v3eWEEd+wsJxMY2eJ4SP2RZQgZCMdEKE2IQPts8o" +
            "PlP3Rob8MeaMzxN+wmEGUjsOPtIYgw+cyfuEMY8keRiryIsxEoG504sZ80rM62WSl7HX02OIREAdOq6WSSITJcZE+b9DY7hY" +
            "IREwZdAWoI5s+HdXy90AJPp4YEx0AUdJpwWiTB3Gvvs9IffsgRZgW8S/phHKtX7qjKpGwECbs7PbEZ4nyc/V41/QnIOPktZN" +
            "IuBH9scqddZfJRfAv2vWIYlwJCrPacUkAup0nO9RqLNvOHwTqDoN37vXT6IOrZREQB3y8AGFOo1FqQGuG3xKndPIvDKJ9j/U" +
            "KkkE6K/dqE5YH/TV0QT++MWHKok29m91JAILXzzPrVj4wP0qdbS+3IP75d7xsqaX2rcqEiG44fsUcO557Q29fii7aG6T0sTK" +
            "B4ObeCGp8/MNSB1EtinblBxIsY9Uir3/s1ZCIrRrkfrl/CHfyq7YTyOqlH5qeD61FazO5MHxe2Vw9L4canCEIbbDK+oQ+/29" +
            "F5xEwICr/6lSZ3OuDUrADQPK5SkOSLT+mgtKIuj+5GfrFepUF9izJs4TI2tUEj3b7oKRCKnz229V6iyw75yhi/ea6uJ9e/cF" +
            "IhGY8Yr3VOpsGRQWEeDWwRVyy4FEa664ACSCTk+afhqpA4uTw+PCdQmQRGMOyUscLzvzl/NNIqTOnbsU6rDi9AhmUyBR54VM" +
            "IdH/hp5XEoHxeq9UqfOfGyLsflC68TOVRCt7nzcSQVcnPFOnrGuPTLRa11LKcZRakIj74xGZRCI7NS3hvJAIqfPrHSp13uoq" +
            "U9m4nQKn+2AY4npTJdFXt58HEsETey1XqfPFzeadLoc9kzplZXZKIhZhXCTRNpVEK7LOMYk4nsRPPqFQ58cnBFPqYKdcMXlt" +
            "7emmxjO1awsvJ1Z38o//qJDoxKT4c0gipM6vtqvUWdrd3FgA4br3mphfmtYMlgvNuqBHqUqiL289ZySC51y6VKXOjlsthnye" +
            "JMPQyLxeSQSRvHC/9Ho7c2rAhVu2qyRa1vOckAioEwf97KPO8cltLOL6POm9A+YlSfSIaHz4TwLj7uhtDgsqdz15TK5cZMef" +
            "ahP1pAFSZ8g2NTKyvJeViXhyeTVzozkZO1FVdYLJH92s+nJLJXLpMpVEXwyJMomg9u4lKnW++o1l7Ry9pBLbCR7pvCFd4uPT" +
            "b5pbDfyBon2XWEzTaKHbd6okKukWRRLJofyjyhBRNzVE7/J0PWCFe1/oqBZ1eA6cZShcZ4kJB7cpJxWGHn3MFa0oCxjm+k9U" +
            "6rwTap7nyQMy/OM4kPAUZmAeKrjluNyA+0PpkqwVcjdDF3x2Y1SSBlCnGsoHP2tYKGJSmrBPEiXx7CDi8t9IXWRQPRRKe9tS" +
            "GuprdsfXKoneannSAF2U8bUqdaYnhBwYBNn8XjaWxAUWu8gYKPSy4aFMCiRqO0N1rlqceYKH5fpD+av62DAHRzZIHi/bqusm" +
            "sMOnzOuRNhDORof3WaUmDVqUeeL1ofzQYxolHeuwsXdTQW+J32FFpzoQamesvktdl7KF6eYeYijqNIfyz9hcZ/PkBiRbbbIe" +
            "JiUph5ES19thNJAoccYZOWkAJBpDIyERGGFguUqdtVfZ/CYJZCID+nwUbGVKNsNMzCbaowM87Mq1KonKw888YSj/Za8aZ7rH" +
            "9nQokELm8bBXg7ucpwvwSqFNOiOJIs48aUL5DUUp9n1agTyNKF8MtpdAivDKVNtfRwwuNWeeRoYRIcA4679V6gSF8kPgn4Qo" +
            "lxAD+y/GK0+FMZz4M09IorIBNnFgiNIfyq+8PzxPSiAFDLzOL434vw1jJSPCGQ6RRPdVqhGyV+xknuRQfqWaZygKN0TMk35M" +
            "ktjprvoncTSjDn26viSs+jC4/WKjQiIbmSfoob4b1BD9pvDzPJS0O4TGepwEjf9PIBGqk0iYQ6Em8/SvfpaINKH8qkciccJ5" +
            "slSC9cqBZG2/US6pCtYzrCR8hyYo82TGCJltaijfPT+yPCdOYOjovBrgvskO3EIEwPIicci0macHTEgEFV+1Tl2jlGVH6vpx" +
            "tEJuwHh585g/lvK4XFhOIlsX4ohYppJovVHmSQ7lnw0zlG/8qFwJvj4im05hHhF4XsCaZsrPFrMj9YflzNNB88wTH2Eo37AB" +
            "RbDYhUFoy82qCYaUA3WgcHYL3Hn0CDSZJ14zbFwZaSjfYPKGBaRv+b599kPX5f1hxufKAn4NbZEzD6ByytS1zfqrAwYyjk6S" +
            "qQNGqhnd4uw+pUkbcRIDUymCLoyHvZ9AW1gxtGCUP/M02c8RntyFj8CnvNEpColxSuJgxQmjqOhBH0T+AI68QFq8Htdknoap" +
            "NOHJa6Ib7fTpddGJWnC+dDwsxDD+BssuxvbcR0g0wgkAL28rYnWLC5rxL8bhoXZC1LaoQR9e9NTXzfHPnX9ORttFKZhDxtbi" +
            "QLqoGf8iWJuyIiJEL+4INblypy3ftWfPrren5gjRDGnyLp8rXqzDP4ePi2bEkdctpaMncfwcQ/zEFd2YKe/rT17gohsQd5Hz" +
            "gv+ciYPfwe/gd/A7+B38gfhpHFWFCy3UUCLVC0c1jhriLyIxclKLM/bf5rdJSVAksUu3UJLRLiExQSeJCe1D6nVrH6xnU7W7" +
            "oprSZn4wfomd3HtgvyIHjtWdspa6k1X7g6WyNpTeqbrayv37I1Q97FM9sPckroG1+FmMiRY/rPEkebOFIhL+KZmJ77KRWOtZ" +
            "KIanCh/dXj9+gYxiUqzZX2KPqjFiStu82eRba8vrbdFmFaJXa0GPTSNIniDj21VliqrX07i4TeCqqFtWgGzHgPvEfjnZxjKg" +
            "/91uaH/T9T17B2r16TEbj9tVmOpl5/SrwDtm9+iTpZU+3edixKjMQrX/h6g63a/aVRcvCJTNGMzKtRiBO9czkTWm6YsLcBhe" +
            "YzV0r8HsZIHBhSeZ28uWW6m+iWPmQ5pYkCZ+6xee24r4b+JcJtOgwGU2IP4e8ClA4rgJiH+dqR5cWIf4J8CtWonjpiD+d6xU" +
            "SxH/qGZVi/BZBeL/pcXutp4y/m7aCVsg4xH/Wqt9YmsR//igHJhAJiP+lVaqSxH/SBvpMwe/g9/BH/P4bxbaCMYSJ2RZ4F9n" +
            "qgcX1lnif8dKtTRM/NkWt3RoBPxN3fX45fF/lVXdq+Tx3wD/lJDz12K7+DlSjsuB1dMXLF5kKG/MWoT+07GO2owET/IlaPcP" +
            "s4oWmUjRrB9wX25+EE0E8pgELlCVueqcWZXo8z9iA7+ATQ3pSHnFz3ReB0cGMBuuH/YsF8Tua22pSjk28ggcyZFTkR5zgdVO" +
            "ExurtwUVtmHm1EIPqnWz/wanlikVvrCjuo2zkwLkyFy0r2/vtV5EX0JRZB+4uCC9/vXIb9nPDRJfr3lYfX+DOAFH+p0NrdqQ" +
            "bS/EwJOZZ0P58CXtgvNxHMndFYoDO3MNMdhR3XWd3QgJJVljtuN2wW9Kl70dKMtKP8XU+uFJfQ3TiRxpe+fCBrjBs1qruKx0" +
            "tQcUG167s60JBlAdWtwIquIq3TNL320CVU/x0Lb2Azw8euTQcTODrtyL3VxGTNKJ+IBa+CrWJeqvJNZBcS0xP4YB5W1/hHvc" +
            "SforcvHZeBJOfCpOmIH45wjxmmkkXhiJ+CtMM5Uc3/4IPO10d5jlNFNe99NQfKS9xf5jjs84hvh7aFVdQlcsrs8I60yDQJ5B" +
            "/C/oxhiBjED8W0xz0ZSkyPjTtcbiSLqMP8UiiU1JZxl/hlZVKa7vFFb+28Hv4HfwO/gd/A5+B7+D38Hv4HfwO/gd/A5+B7+D" +
            "38Hv4HfwO/gd/A5+B7+D38Hv4HfwO/gd/A7+1oSfujRnbFw0JP5UGX8G5QP1eJoh40+1xN9Fxt9Vq8pRubi+czj4aTw3DfE/" +
            "T/R7rPJl/NRlUhkvJMv4O+svdJbxJ1sc8eaFTjL+LvoLaTL+tDBOhyO4mYh/rishLlASXAXy/g1ishkEHpF6FJ52pqcrPlAv" +
            "3tXzDBQfTbV4YSshXfAtfe4g1R7Hffa3fQadEteotSfxTMbp6prqQKmpxtdJSg3lk1KNGsCRgcW78b0P0mGtYk31YSz17i7O" +
            "Md3/M7B4D/7eDTNWlb4rHmhzAw2laZtD7qXb2y+4No5MCbkLT5xisv9qamjVafZ6gAqbmdv39ozgwza+Yq+bVXfW76XjYXDC" +
            "l5UaKiqlHpHlG6Dg4XtlQ3WknQbw5D58f4nERK+JSBK+zmSebmyFofOQKEJPS+Z6UKlYEzyIUpJ8RPSGUvWKh9rZGIQEslry" +
            "2NiL+Y1uDOLJrfb2f94SZEWe3GZH1ctus9EB1Hf+ZWruHXcZy9DBD4OZg+YogYzGV/V+PnjIMGO9YUMGf44v9R1tsH+4UHKL" +
            "bJuVagW+/3GE/f3PORa3pFns3w69/9l0//bbVqqLwty/fRMfZ7IX3MVb7j831RPieOv95/+wUi1t/fv/V8T4+QUHv4PfwR8J" +
            "fl6z4XirvfM7l2o3KscLE+2d35mo21SNqlPl8TPk+Z2CZlVe5+8HSHnI8zsy/hR9cb69+Svf4MKf7M1fww1BU5I3qmB0s1Ti" +
            "1v8lk6ZNNZanJ7/kxReyTxk5JkBp9Nj8lXhueHehmd7UaYW78Y6V+WNHa2Vc/ho02TcWqpN3ourfRyiqBaPy/A3gSCGLQSlU" +
            "vn6UpNVLbu1RGfm8ieX5HaODKr6zMdaHcAwP1USg6pbq03w9wJHLmB6wN7QYNyxSxfBUffa7zNcBHMmUYpE/UqYfP662GlaU" +
            "LF2iSOkHZZs+spaNf1viv12VpSWrQ+ltKltdEqQXpurSkhUNGFwIxC+yqhj6kWe+CpdrWvwHL8a3pSpi/pab5pCakdjQ43i+" +
            "haoCf/FBA/wpJEZ+pJqSFAe/g9/B7+B38Dv4Vfyp1MYU2BqEo6kG+KsSY8f/STTwfw51S05NiQlJTe52SI8fWlBTdbAqJuRg" +
            "VY28XMv8qaxfshimfcQYEkxEsSwffkqT9jMx1qwvssokJYHIkbzdYow1QBR35/nDl5TEZ/bKjCnplRkf+AMMJAYlELSdF8a2" +
            "MqHEkVYg/wc90n4x";
    // ic_belanja: alfa zlib 2057 byte
    static final String IC_BELANJA =
            "eNrtXWtsFUUUnpnd2l5LCwWpRgP1RUsMhpdIMAaBkBgMPzQmJqKJERCIQf1plIcxEWNMhKRVkBADqPgCwg8TfyhY0wdKaqxW" +
            "TCTyMoYaoIm2VqR3d+Y49+IFdu9r7+7MztnY8++mt989M/PN+eacmZ0lZNRG7f9t1LZomL8hMSvyF4waI42rPzjU1VnQuj7f" +
            "89RE+RXMvb/mdyhp/WsQj4BFtgA4jlvUHAdgM+IGrIU0L93/PA3PoG3A5EFexn3ZAD50E0U6B14FF8qaA+uIjdP/bwQv778r" +
            "erGqwCAEMcGnIw2iFwP578BLSAnUF4Q/co58R3ESaEeQ+QtCOEgJNMd1gxFoI1ICbYWRAP5z6GUoCcTGdAB3uQgSgTBqMCW1" +
            "uwq564iERCDJigXv/fRPIcr4IhBSCcusbKqamqc0X2Ut97ZeBJEQCSNWIWLP/s07AnglLDsGfruGzL7gmdV4JaywVZF3ZJ8n" +
            "QcKKkIre5yfQRrwEKhSXqk94GoBWwopmxq3CSYKEFfV/gTeEoo5AhQhU4yUQXgkrbDZpBSchElaMQImOQLTmpJ9ANMkEEtyZ" +
            "SRMVgRZ6CeTCPmInZw5LCfMSSH54Pkssw8YsmwUbAJ+EyQbsm5vCkTjSYBFI5GU1P3cfNmvdXQfXzyQBQrmUMB+BMrVEwGB8" +
            "R32ABuRJWPZfXfMm0/Pe68vXxPMkDI+NwCGLVSxhiCwNT5RfDhckEA5zRU95KcqTMDwm4OLkslM4X8IQNUAsDrJ37ZcwNMZh" +
            "SRD/8yQMDX/clvISkJeFIer+49UBlvNoI5ADrUGyKbQSxmFhkHIIVgnjcLKa0BBZGBb6iNZg1SikBBKwIJj/OCVM0qeGUBIu" +
            "C0tO9EErYTwofQpnYRjoE7gWhTACVUAflBEooHhhlbDA4oWUQIHFC2kWJoJHH4wSVoF45QagDZOEOdBW2UZEhkAiodHnEoFS" +
            "iAhUkXjlIlAbnghUMX2QRaCK6YNLwioUL3QS5oi2ys8BICKQqJw+mCSsYvFCJmEhog8qCeNh6INHwjicqgl1CgCJhIWkD5oI" +
            "FJI+WQk7Zb4BocQLEYFCiRciAomw9MFRBwopXmgkLHT0QSJhPDx9MEhYaPFCEoEi0QdBBIpEH/MSlqEPiXL8zjCBIohXjkCL" +
            "TPa/iEYf0xImxStFop3eNCphEaOPcQnjUeljVsIiipfxCKSAPkYlTAF9TEpYZPEyTKDI4mVYwoQK+piTMAXiZVTClEQfgxLG" +
            "1dDHlIQpES+DEUgZfQxJGIdFqh6+lAT6Ne4GKBKv3AB8GDeBFIlXbgKsDXTrCD7xyvX/4pj9l/RJKaOP9H+OECLe6POmwidH" +
            "GbllOF4JUxh9sv5PHozVf6XRJ+P/HelY/VcoXpf4Pz/e+O/yGSof/LbIw7HGnxHYqvS5dZtsjk2/BHc5tNcqvXmC0XZ//3Od" +
            "47Grlqh0n5KJQ77pq8/74R93zydK3Zf0f8A3fTl8/+TUZg02pXmSHexR5Yro/4qX/hz2aXwm21J9YwAjHR7CcHG0mlQxTab8" +
            "tgBKGv8E781GK0gVSYxZ5H4P/QWMNNEEXStik02e+gmHXosk6FoO6qO/A9uSda3OuHO+W1EeSda1RvOEl/5/35qsW3WWeqMn" +
            "9JEkmUWW+ejfmiT6S/+X+/xflzD/H/P5v4Emy38v/134Qi4ekuT/PcJ3J9DjMVwJxCxbjUZS0nDes/wRwl1/Y0xdp6YBXXn5" +
            "yuARzXcCdXfuX3mdGpmxyQZ/9htPMn9mlZIRYGQa91cPRRxX/qh6DwEjh0TM5edLgSINz6rZAV4CJvwHzocnqZgDjH5lpgEO" +
            "vKBC6y0yI23kGi9XdCjawn4R0maOcChJ9ahF9ptoAIeTtpIBoGxMt4EGyFRbWQ1oXAc4Ivb5u0XVWp2R1C6IeRdVqs4sZam2" +
            "jMNP/wGxjsEIbFdYKaCM3L5TDoDruHI9od2448KXKaXlRNkXs7b1x9f/O2sV18mYbMHYJZs/PT04NPyXXhs6vXshUV/mY1k+" +
            "psY33qDZJqaU7wPktMyOJ/u19BX5Yrn0lozaqGEqpDPbshiz5PylycP33iNu04ThZ9Cnr97e3tnZvn31dKL8HZd68eXSp37t" +
            "15dTYLfnuXql4qIZX+rVo8cyy/HLhRn4ZRlRtwmjGZ+Runcl+JW328i1IcD7dap+QDM+I43dEt2X2TlwuFHND2jGp6zuSKHU" +
            "Nw09YxnDj2+RvYUz9zR8rKa6pxXfIiuKZb0OLI/+A5rxGZ1wrtgLUzk/OyHqQQjd+BZZX7z06UbfitSMn7kNuvgLL7k4EfEZ" +
            "Cd34ZW6irPBav/jxbbKpVM3KES9HG2Dd+BY5UArfhQPRNEYzPiXs21I7FxyORZxeuvFrz5TiJ4cTkerz+vHrzpY6eC7xbdz4" +
            "9tHS/XM84vjqxZeT57NS/HThYLQSn258u/Szm454I2r81ItvkQdLj+9DUfVLLz4l4weKP3kkYKCBUMz4svVvFxeYzEnQiAtc" +
            "3fiMtqSLvaxZ8JEp0dfPevFl+18vtnHqwGsq8he9+JSlfig8wi70XRu9SKMbX4boqecKxWgXzrcoORyiGV8O4dyB/CF2YGCe" +
            "miKfbnyJMq0PxNUHUDIf+u5UVaPUjS9x6tvcbHkvszGbLfC5b9WrfD5XL36GhnftGb7SPxc+upuoPIOuGz9bnW9aubenP53u" +
            "7/lk1W2Z102TBOHL3sh2R0PTzQ1XPiUJX2L+9yZUXRvAwfD/BaQDgqM=";
    // ic_ewallet: alfa zlib 4522 byte
    static final String IC_EWALLET =
            "eNrtXXuYFMW1r6ru3WVfuDyWlyACC8GovC6yPJYgYmQvIgIxxASj0eQK+Hk1GnMhl4gaScIXuF4JPoIo0QQDCiiYVTSfKIiK" +
            "F7KA4aU8XEC4K8IGFtyVma6uc6uqu2e6emaZ7tnHDPeb88fuzvRM9++cOq86daoWoQxlKEMZylCGMpShDGUoQxlqDsKarusa" +
            "vlDha57fFxz8nImL1z57c+sLkwEdjdkJgg5M5n9feKqP/s0EyskAuBuliRFgXSOaThJ/kGD0IJhUyt80YbZ4I40MMhEHBJEl" +
            "YDKwiFH4XTowoKG8qYveWDKjq1APfN4PFlSAARFiBixGmKQYPkHj9kk4p5cOF/ZJGrbcbpvd8DkZ8BcNkRRLfxLHYRkkbLy1" +
            "gL+jNQC//wEPfMFARV5KGSC462kbFTO4Zlf9qkRgxXHgX1MDFCCGgXcuSmUg0NDTLqFSDrBuxbWxasT95tRzceALBjYXp44B" +
            "gnvXRRyK9IoC49YZ7fglTYE/k18DiMvArh4pY0BDS706zSjn59jCgYqJo8eBMohPFD67PEWhmOC+58xYXGIQwm9MwdhhMvdF" +
            "MBqCLxioHpwaBjT057hKDSwMcJ/tWHRUvCHG8XgYOD0qFQwQdEXIZA0gGh+B33v3+eGLj9eNR1kpEP9L8ZEZcGyILVAdDf8i" +
            "EXxh2uGbWzyb0/BAGlf8BuwsicC/qc6tYowapiT+W2UAprW0ChH0agMufX07yyNyvzmDufymqX7c7ZKYCf8RL+41p/YMMeOI" +
            "n2dlf8qydJ8nl3NFnuyg53+dXTd/0vAhQ0pH//vz+6Tiu0YGHmlRFdJQRRzxcznORzZ8pP3RJWP+2Y+mdYl+P/dbfzjlDmqc" +
            "gcdaMJ/WUFmciMrfuccGoaGL3oxaLmOw+ybOFtE1SbpQ9u6LTJcI+Mg9g1ssnybob7Hip/D1FFuLdXRpZRQ+52terprYYZGo" +
            "lv3D7ZzCsDyrhdJRDY1mZqzlfukEoiz0L1Vu+GcmxamY8Byp9Wq3FAx4o6BlkiGC3o0RvwF7L7PgYx2Vn4peN+HkUFv2WE6U" +
            "+U9s+1f0nHsEDNjUviUY0NC3Y7TfgPfaR/zmreHodWZ+PcIOr5o7fEg5ELRKHYFtXVogEBD8gUf83PpW5trwCZrt9iwUbrfg" +
            "C+Mc/tCqPfs/WPijDjYzhBTudIuCD2KvZmdAQ+O98Ck8jh2/iZ5yxyYKyyxA/MJ3/sd598SCjhYDGhoUdscRA45c2dwMEG2L" +
            "ip8DmBnxmwUr3emyaZ7sLL0iQa3/LMaJ8vTB4N8+eqMFU0cLlJsZ8EVp8zIgJu3Uk3/dZiu0jjptUhI2CnMkGozafAgGdekb" +
            "/FiOACbFNYyp2euYZmWAaNsYVR54ckwkYfvGJwp8k53qiKXLyV4PoShMJmbL10sGNDRfqQvx+52b1IwM6GiKknuZcOAK+3EY" +
            "jfSkywa8YIN8iMcnT/5WXSxYI/hKzzzCZPQW1FypBMb5e1Qgm7vZ8An5QWyuP5FHA678fc7FyVWftDQIb4u9dDdppkiMUeHo" +
            "kQrlR/x61qhRI9Rr3yprZX2p8+iykR4qG1lq37HP1WXeS2OyW7ACfYHV8TWVsNu0Yyiar8USafhrBGXo/xURse6ZUtKSn19i" +
            "HaeJEJNDz3+UjJu19MVU0pN3jm6DUBITNP6NNtM31kHq6ehL1wVf+dYQufeQLO8bqSUq5gnvDkMYB4PfcwPPY0yWBvJnnIXw" +
            "7EABU0ND/xcME9KFeOa4TPc/Ahq6qjZxAbZFx8CAl4hfT0pwxyPpBV/WiX7t14g1tCbt4ItJxdX+GNDQxDSEzydo27L8hAGM" +
            "tUpGIR0ZmOJnADR0DZhpCB8Mtt5PHNbRs8xIR/wMQt0TM4Bx9u70lD9XoNsSVyj4pDstpS890KN+8A8DBmkq/5cT64+GymnI" +
            "SpxMlm7430+cBAnv72ouoWnEgwk7EuMnaHDFwt/O/c3Cl7fvr5dalzYsmLA9UNVG7/Ov894JeRZtLwD8ctKu2cuaPe/exADo" +
            "hSh/TKwlq6v+FAZmXnj4rcEQLAxYmQ5D4Bc/FpU916q4qF+U74SUu1Mf+LG7J5hEOvY5B7mPQarTioT47bprm8uGjBx6ebH9" +
            "FnYWQW+qTbEOJcAvkOZf98CaXUfFmolRvWfDnBuLIou2WEcD9qeWgfPiF/petuSIq6FQ0PHlE7Kd4pGOOlemdGJ2HvyYQ5z8" +
            "PthLnUw2j9j9Urt+ottDoKHi7U0zAozfPTgZZmUD+DFGpRvsdmBP3YLjrRxnFyA1dHFVo43YpOGkb7E7Pn6C8MPnXF1TPFox" +
            "pQHs6UJn3XxgXaPcqGkVxYxzNVWf7gtKnxxYGxc/14sKJT5RUF5yxir7WAzo6PuN0CDZC3do5czxJZ3b5rcKTnk58TPmXnuU" +
            "XlkG7POQMokJw/FhFgNZaEmyDAj0R564JrfJu3p6HFJXz+H1fm1LXlAU3YCawfbCf+uq5HIhjn7b7RdZYZHgJCkOfNJ2twf+" +
            "XrkK+x6o7QLVvaQRi/kNTcbjQNVP+H2behMed5xrVadO2f0oG2fh76mdmwZUtpLP1uI1wfkQ/qI27l443AhSlf9eT0wKwXc4" +
            "Uxq61tO6YMBCu6lhmBlUgQyonhBFz9PypmoXI7jkK08bBXw+WOx6wn22gGLDjMIIyQBBbwQMwwZs7emgJ/bv3KKi9sUBqYNF" +
            "mtt4X/Z29TxdLJ0sRuR+CmqLzkfEsoDyYEHMgL+1jjR78B/f/P6Tr2w6eOLEV3UBqd6iXpEqioauUqokXMb3OQs1XM8mhajK" +
            "wGQxABhn7w3CAIV1OZEeP9R37seNTUFKXPiXe7zM76PbcHA2ulPBSdlmaT06ejiAAvFhK4g0yfVfLusBorrEkqYIfoK617tV" +
            "xGQH82UPhd2foaM3FfYYDBWCJGgQ851EmOxwZyd7KlwQaopFwQh+Hd2nCNKAB5QCo4avNtU2wd9bQSz7E78KxKg5ymnZG7Cr" +
            "aUoxEfwYbXSvVDD4+huybY1MWz8nn08IMMr/EtSmsSxhHRp6zm8IMGCuA3/CmfPt6EkCP0FdakHJe6pbcXgamsVfPM+fiEnW" +
            "MY8PLRUDoKM7fBqAyXY5Ue+GsLd9tLH4uUiUW5qwUxNuh1QZoXCoJ8rORn3rFU03YIaQpoaGU38WYMI4O2YMqlf6/g0+FDTJ" +
            "0qSDX0NzPJnPQaEeBL8DBjU2XIxQz62qnlNYIT0oavtPX+Kj8I58FiZtDrpE5U7VWWPwV3jcy+m2Ev+gz8TLL1a+UuNBSeFD" +
            "of8YZR/1iX+snXMsUfYF0I2zJo8aduO01TXJ1MUc/Bi97+0IHie6ZjBqPejbD75tP0tVh6pCfpnr2Ad+HBCFHRqW9j4iarr8" +
            "e8/2czxcp1+cCM6AjR+j3H1e9XhFOguLvbL34hgplV8maLWfx4poLu+H3458nML+0VYKp+kijetREZiBCP7OtR4tMM0xsuvd" +
            "qtxm/THOrS8XX9bQMl8OiDsB+emhETlRqOzs2mkrhntx0KJMiRPOezIvfnaoG8rCkXrWGq+WMOhvIXrBx0MpfICJqv0m7CtW" +
            "1+B4Rrci4AhE8Het81ohn3z1E+mDTNAJ7nA8xk1eYeH/iy/8v0bSnAqqneeY4VJnt4lml1oJuehAsBlpRH9aH4qxwjDUz+7i" +
            "tNfq6JcxMPuKL2P0ug+ZUZggvI+GxjqPobAosq0h8ksPOiON+J+YDSFCZUNQ++bD00YJBgju/bUyAHxyUyT8DyK7EvsfBvWX" +
            "iSfpaKazXZ7VXSo1CqOcW55f/dNuzp69rYEmFFH/75EiY+ZvenW6Uy7b/Yxf5rnEQTWDdvx/3vHE/t+Ew62kFCJhhsJaOxr3" +
            "3i5en5gokXjTSP/4H/FOvu4X708OhcLsZL4U9DrP/OBlK4G+5Cs/+PfbYWaHLQQD7pLxBRfuhTClPCEabHnjK8wg2VAU//We" +
            "+HuqUNOIjj6FevOfBRJ/hWebynQr/7nBl/q/bwfrTy38XBXHWAZxr1UbCMMaKx0pqkkGP0bta9T883ie0Bl8C3/xkNQf8qlb" +
            "fxgz+kmNxj/35X7WWrZe9LmNH+rtePCWlbYzdqqdlJJWGcQAXPOvtUzZhFLfQ+b/qOy311v2e4kyP6Nsu6y+EM+8rCH8r1j4" +
            "29vuk8HZbpa+2Pv4eAraVeL3JjI+8WtiU4uiHv9pbxty/Od9nuuzLIfe7ksf403hdQt/4SFH/uFvWvJfYcnfNA/lY4E/Z29S" +
            "8se44AhT9OOLjlaRMEuztskdVi+f6Sqfjyf4eZy9XMK1w2koojDRMp/rQKwBsBDMs+RRXJ+M/os7zfT4l7/KIoez6LjUc3WR" +
            "nQ2/6KdDi08nrO2O6O/2bQx7WxhBz1jl6I+LZHqKRzMGyeDHuOiwqTr4JcSp/yA0T3VPZn1PufUJdTztR1wmVBeps2U+IrKA" +
            "hTF++ARA/fIOyJpbPp6U/5dfneqp3sL6gTYDl7+mGhWFR6X4dfSAv8cxOtSKv9Oj6dtop4Ww3fjv9bAtDRdVJyl/6cu8DITL" +
            "kajfDqn3wt8rahL8cbkH/VkbhR9a0a6/YeOjsMmug2rOmqdYEpmbXP5j3aL7l2r2F4LbuOZrZCyEVGEapfYCwF0+H0dhqb3m" +
            "8TEzozOaLHWlX0el54KVtNz4rW2xSpWTPYVytBz0C6WJlYnSgwWm6JjPdJcn+zlI1htnOWPMpXBDZIJhbzq/5LOAa5oKfn73" +
            "u9RTJdhZPsFD/U64dZKFLVcnPv6Y79FmMBzL/KDrWedmjJ27WRx1hCM7bK7cH3RJVsXPEf3MvXYqwvBTP/gvpUDCh2Khs4I6" +
            "zH/VxoAnbIf73xEj499d2F48lZOIJTNOBV5R9uAXDoKpm1k95TEu70ctY8NawR7/z+MJVRss85BOJyMS4iNxdM5llvw7374l" +
            "ia4WL37OQPkxoEp5zCVjLvwzt9q+Qm/o9J+GBuCnUus0dLv7yCx+zy2rn1jw0vqzSRWwYvDz+3ddBW4O1FXbjf1tr50VtUSf" +
            "5c8jBcQKUctcy2nR6E2TWYqNxS/gTdltbZVRwfPXR+6OdqDcEVBeFB60vVbeFvd6oCiAJlv+jIdflDHybvvIubPJxGk9kpk9" +
            "9xTZB/7xqdPUoE1kjJ7pjayN/B22NVH5PC5+S8TX/kHdZV21LNr+w4PaNBZ47YTnI1bEJaj9OmiafRHx8VuJZ9aAHy9e9eGB" +
            "Ywe3vvrcPcMLUWTVlpvhI8m08FH4pRVxCSLzmPc4o6bEbx8PI6hVQS5W2t+48DuuSarYzQxzol3zwWjEu9AEDckl5+lCx5HF" +
            "cRI9MJhP6dHkw0n2jjFWN9wuGfIbf/dtJv1CY7Yl9krURa90GWDR/tlnRfINrCacLHWOcuF3HTh7Q3Xj5N/H/3ZUS6MunV/b" +
            "mO5VE2qvc465kr/ajpxy78JVq5OlTgm6WIlozyGEyAQFkRFLzzaye9gEY3pkCyxpyV3ROSPmbBUm10iL44FkadvoPmosD8NK" +
            "mhLwn9fz4g5tirt0HzD1wVcPQbyuxCSMmML+ycKNNbvsNVRGQ7XHa0N2yZg2UdMzV8C3xLxCb+ZDHsQZac4jDdqEHdsigX59" +
            "cgFyDnNPinzhZ3ZvCDQxibh1ePH13Zpd/s3W6C/H89S2Fx6YPnX82PKxQWnciBTjFw24jfHEe/3s/ypr5v13ojE8qf4lau5I" +
            "B/yNiCIfZ/Bn8GfwZ/Bn8GfwZ/Bn8DcH/qHpi9/X/v2B6Xv+w1uJKz8Edf8qTRkwYIGPA2iwtiNNzz+xu48SGsAzLE1PQDH6" +
            "+qgcamhMesqfss1+jmfFWP9Hmp6/dIevA341dHNann/FPsn1dwQcIW+n5flj430eoMZd6ElINw0K281T/mpY14TTjIEwrMvW" +
            "AhwgWN5Um4Waqm5XkRfk7BMdDdoBaXKCIxP/omt+wH/apqHCX50Cef4nTSGJh3MUfy8PfN4057b7I3vSQf41r32XJPFfYsRy" +
            "Nhlyy2Nr/5pCem35z2+8GCX5j1NJmvyzz+RXneRCm5ZK0jOHimcoQxnKUIYylKEMZShDGfo/ToWxpw==";
    // ic_makan: alfa zlib 3650 byte
    static final String IC_MAKAN =
            "eNrtnXmUVbUZwL8kdwRmUQZGRwFxEI51GRyngKKgVcEjghu2rtQWNxRFS1XEhSOWWgW1RavsuFRpOy60PSJUrOIBcYOKVKpo" +
            "ZR1lrYwswzLv3ps0980wc9+bJPOSe+Ol55h/gBfe9/3yZf2SL3kA36f/v4QQxkj7SxjHmGPOTkiDTOKQ3L+GSfq7KJ4c45QW" +
            "CXmHdy1rn/63k6NwXuQ23TrW/6VZTr44hwQ5HYIixEbPdRw86NG3VtR4dRuXzBl5cq4lwFDxzEp/x3uj8rMxMVQ+97m//d3b" +
            "W2djYujx/Bf+9sUjDwIcU8sB6DVlEwul5XcelrZTC4nACLf+C0vKMmEIjPTqc97vnJ0zyq/PWdwxlgJwGd1f5Mo8z/MpT/xP" +
            "LnzzA8XQUgslcDmjrs+ol2L/Pjjc8wn8lPnpnDq2vCAzZ2hDTootbYOjNyECrR/ey5hLQ+anPi/CqktBbR+EijfSBivXsXGh" +
            "+kJQssVvzBkTysFQuq0p524gUfEd+OEybnuWnShvGDOKlPIduJI1NB/m++tDDd2Bn4VyVueFc64P5XzhROzDvOlfXZtp+8bE" +
            "zfTRMVyhouamUK+pvJVNtUVgZlMOq+sezvlDKGffcdF6AHLgPpHxG5LLtvRVFIDA3KbvemxAU2UReCOc0y+c83Y454xoDYjA" +
            "eOZRJk0eq+0vL0Di/A78RtJ2QgWQq0ia34G7WsDnnYBtr5TpSJifwE+UjWe/jjWlkk6WLD+GE2t9n7WYXPZWnngtkSg/wgUr" +
            "WA74QQEmiPtwovwEpjdOJC0W4FyhmiT5CVyQKz7zaXWxaKGSID/CbddTP0d+rmeqSE+C/AQel0+7zddCnt9HoCg5fowqUj7N" +
            "mZ8rWurgA4kf5mmYP63p5801JcbvQD89fN6F1xQgdKDwY7RIk5//91uaqUqKn0B/5uvhBxWQn10BSfFjeF3X/IGua7J1JcRP" +
            "oNKjTJufLiPoAOGfmvPUm7GSPguRA4AfQ8k2qm9/XuQqOBD4HbhOv/UHkzD99ojM3YKk7L+AmvBzbcMz19GJ8GPoVseoET9d" +
            "gHDi/A4aadJ7gwbE6rpkeJIJ2f8to+afVncjchLmR9Bxp1nzCdS9mrj9CfzY1Px8Bth8MKBk+R2YRl1mWgB6dlhfAvwIkX9q" +
            "r91CDWhMeARNgh861Jk2/2AKnpuw/R240Nz8vOBrC0MdIBH+u5kbgZ8dExqBEuDH8Cfj4Sc9Al0SUphI+18Rof2wFBsLeQny" +
            "IyhYF4XfZZMStT+GEyIMP4HChYn2XwJnRWn+vOrW4aYCJMF/fkT+rwuS5b8mEj9lNR2S5HdgdET+8ImtGf+CSPy/jTB9pdNp" +
            "YZYM/otQDvwYFkfinx6N32f9Jfwum9y0tpPyY9xpV9MAaMD/QjR+jw2U8POucURjlpT/IHgw1IAN+GdGtf85En6eNR9BHsFB" +
            "ysP/CPOfwz8IEnGg377QucN33/6ptP0HBZjbsVHT38P8fRo/vmxXePo04H8g4vjjV0rGnzTOlvF9K4JUWfF+0zLFZ8P4Bzyd" +
            "NGQey5j9Dcb/ERH5d3UJ81dlSmtZdObGJWW9dPkvjjj/biwKz1+TsqRRNx2BRrP2Vxs+o56XvaF0rF78D9E+OMrmryZh/rER" +
            "a/O/R+jxY6h0aST+JaH1ZzhKzEzafzTjx/j6f3209f9ToQYbONPR+D/RDX9DsDwa/32hDRQMx+yO4k247Gn97bdpUUxGw9MX" +
            "NwaJ6M2NVIUHxnl40Th8loZrHMMrUTowZX117Y/hWN+8yrn7mHEC4MDwCPzcGcrXDv9EeZ+YV7nLxmVUOO8AEczv0lkmp18P" +
            "m3cA6vXM1IjxIuqZ23+wPj+BU4zbj89WZIUxOXCT+W48/arQIHoYkaWmJnPZ6KzxAkH7rdQ3lTZed/SpN9kNhiajtLZZwD6B" +
            "R01P0/w9Zcgg+BmhQ74yM5nLpjdrrxh13umbnWayKWaxSw6YHUByg3UV3WUZZyhtZydkFHuOcOFqkwrw2ESBwRBuu85Emsvu" +
            "NQ+dvMjAZD7d0E4URIk1AjHDxliWZ3x3hMBL+l3YZZeKDUYM9gSoV9cjQuQzbr9GdxIWdd79LSj/X7rmSLGbTcbOJpP1qdMb" +
            "NVy2NF92G4mvqb7RM0eKzYiCHxTgKuZpxX+u7ST39AicmdIpQIq95kS8POjAL5ivET+8qbuquTowaF/uTSjF5rdBUe99BUvf" +
            "XFWm2OpydW9zYMDuHKVRl81pE8O9OwKDv2W5OPO+x949qqXBwoGT1+YkjRdyEo7l2qAD3T9suQqCYIkprVse6wh0nJeDNI/t" +
            "GQEonnunBFqNS3GRVE2/ajDkYi9ewlG7me+1YIsPe0Bs9345VeXLweDoS1sO2/5QcY4K+XRa/rfgSxJ7+Jy+5i4n2sCZ7QsA" +
            "nPGyYvLcNP4oyH2e5P9x0EKF/Wse6QQQ773x4OJy+dhVIpeMuguGtgOt2g6kDajaIa6AVfd3Boj1zni90bjOSwSzD2UbCnkn" +
            "1zRXwHeHoBv7rLrYBn36TMe5XnR/ln17pGOwxGqF7xQs53y2odghYCUFd1BdAb93vEljdWCiUNq+MsB2+PPgET7FCkzW02SJ" +
            "Kz3i/IEtfgceE2n02Slm/E+L+Y+zx/+EmL+vGf/zYv4KW/ySPemMo2o9584V7dX2tsc/S8w/2OxyylzRMoiGgwjiTRheFWn0" +
            "2FADjXyEF95tyoycizUheEfMf4fBWgUBEW5we+y6OFc+GRrxSpFGs/1JBIUbRauRYL/HFn8ricZpRvxthfHtKTYhFLkYL3+b" +
            "zWL+mUb87XeKpT1mzf5FW8UanzPiP7xWLO0Ja/wl28QaqwxGDAxle+NrjblpPFJY49m3LXKVdoIr5p9lafzEcHydmP9tI2mn" +
            "sviskdv0K9bos2VY/3yKwHnC8zWPLbIze/FWOVC4+UdZtf7xLJd2tXAXxWefYUB2+K8QLhgp297WhH+4RNrGVrb4h0g07mxn" +
            "wj9CIm1Ta1v8QyUaa0tN+H8pkba1yBa/rMb3dNYfMhy4VyJtW4kt/lESjSkDl4/AQ7LWeKSdAZTAgxKNrJcJ/2SJtLrjbPFP" +
            "Fu8bZwYr5Tx/VQmlcWv0tsU/W8zvsSv0lyw4HB+fOQEMtLOAyLhRkLlkuUmfH8Ey8VGYa2KN3Cy2UMZ/iwn/chn/Vbb435Xx" +
            "jzTRuELGP9QOP4KlMv57tDUicD6X8Q+3wo+ASC32oAF/wVqZtFGW+AtXyzT+XnvEQHDoZnF8mst+bWX84Rq3iDV6Bi4Thi67" +
            "ZNImWeHHcPQ+mcY3tGccDBVUdvD7iiX+cklAos8+0l5xEThNEgkRuKN2+Cuk/B8b8J8u5V9oZf2AoaeU/xMD/rOl/Iut8BPo" +
            "K9Hos5XaLqv8gqiXcfUhTv4BUv41+fr8l0v4eW1aceAJXCbh5y53e33+YVL+VQU2+B24UaKRsh3aDmTwvoFM2uZD7fCPkYQP" +
            "UuaV6/P/TiptbxcbHdiBx2Xhjz47Vf95ledk0igrt8P/pJz/dH3+WXL+E+3wT5Hzn6V/P6hKzt/DBj+BZ2UaPX2XlcBf5Px9" +
            "bCwgsNxinixkWCVN+jShL3lFNzK/9ClQj12v/TyJzBkN+C+1wK/S6Gm7TNx9lL6v4rEbLThgcoc1cJke1eYv2iCXNsYKf/5W" +
            "2YUklz2rzV9SK5c20Qp/4Ta5xhe0+Uv3yKU9aYW/bY1c4581NWLouFcubYoV/tIdco2ztZ936pqSS3vGwviDoYv0Dq/H5mnO" +
            "mBi6+3L+KgvzL9foyvkXaf7GT+C+yyPPX7PAT6APk/H7bDnR5R8ovV0ZOMA2lj8XSK9++Kxa84al7PS3XtrnTvwOjOoNAcp2" +
            "lejy3yYKJd1/Aplvg/9aBf+eUl3+2xXSvim0wT9MoXFvB13+0QppNW1t8N+m0JjSdFkdGKuQtqPUBv+9Co3+Cbr8jyik7bYQ" +
            "wh38gpDiAkZv3fdhpir43XIb/NPlt4Zo+E2x3GbDF6XSaMbbX/Hx/1XO7+meGSLZ6W/9BHB+/PxYHHy7P2jzVl1+xesSLrs6" +
            "/gUohg9U/LfravxUxX9t/PwIlqh+v+wuXY0rVfzDbJxAfqzSeL+WRgR5q1TSboudn2tUWmyCJn9RtUraPRb4i9apNE7WGjG4" +
            "M7dV/jqJyx6OffxRa/S4A4y1BoOja1XSpsbOj6HbPpXGN7VWLBgqfZW02Rb4KxXP0XAHTIufwI8UV4A99k7s6wcCPRU37332" +
            "qSZ/PyX/Bxb4eyv5V2pKO1fJH/8JavAgsYr/yzwdlcHLJJ5C2scW3PdBSv71hXr8Vyn5P4vdgSdwpUIjZVsO1eO/Scm/JvYQ" +
            "YgduVvLv1HIgA2dOJW1rafz8YxXuF3cgK/T4Jyql7e0a9wDkwFMq99HXeyDVgT+qpFF2UtwTWAsPKnt6ty4d8d3TiDei1Rqf" +
            "VvNrnRkGochK/t5x8xP5eXk9/4V6/HNUT4j47Mz4+Wer+a/U0YjhTTV/7CHcSP1TeB53+YiGMHhPLe3yuPmxavsk0DhERyNS" +
            "/zaUhQ0UB2ZQZY/rrzn+qKX1ir/9D1HOmN+U6K0fblGuH6pj30BHcFgNVXhML2n6j2W1vsL/nWFj//Bx+QDk6Ya8YHn4VfAj" +
            "vCda2D/EpVtkdZ5is3TPT1HZDtlriKmMt6NjrIDzqPhB0xT7tBibxH/6YmlL87GdANZraPOnw6jnsi+7mdz/upWJpa3oZO0C" +
            "8IA1vK27XjhxpXNKTRQSGPw1l+ZlS3uxna33Q7jK4l+ty7bY4ssM36oiUDphQ/bQ8/bFYA0//fBW4XmjX57/ekOaP/OGXmD8" +
            "TBuXdsj5981ulPb6tGsrIa5H3yTTAMnlo2Sk5aozI0V8qypbGobv0/fpu0z/A7sSLgU=";
    // ic_semua_akun: alfa zlib 4481 byte
    static final String IC_SEMUA_AKUN =
            "eNrtXX+cVNV1P/e+N8uyKywWV1ZgRQRhXQUNJEiMH4nQfFr0oxQ+TYOmArYiNu0naTRg/JGittFqMVlNrbbGgjUWFcqqUQP9" +
            "KCtgBCNtswvKhx+B5Yc/VpQsuL9m3nv39L6ZnZk3O29m9p57366ffHL/2NmZeXPf95x7zrnnnHvPfQChjUNtQ0tnS0Ot/C+8" +
            "WTB9zb4Pt9xSDWCzsAvkh9/c9Mmnm65L/hvyvQ1QfevWj/atmS47M9s4XHEM/XZsVgECOCzrTF7RunxEKAUcYk8mL8AnYyF9" +
            "+OhHLG9NXtC5rCCXiPDZhJPoCBQOtk9gPJT7cxFdITxP0njHSPkB6wu/rBFdT17hYmNZX3xMMnzkHZJFnrzCRZxrdgQsWI2J" +
            "JGsSuDqsa8asFv++svkvh1eM7DMGkvsv9HYhX17IHQGf9yNXHPYZkLzAFS0WY+bgMxj6G+Elu/bEb4ZCmHBM9VL37qXg2G05" +
            "UiThN6KTvsDBxgABScm57VgGvd+DN9WkBHEYH8dU5wLj40O6tuAq9DDTpJzh0duzUpQUHif7vZMVoaTk3H4UffHMNA+vMilA" +
            "HCZn+8bJofgvxcD9+0hRUnic4NdOrwj1lZz0r/FSs/gnBTqfFGY9YOgR4WFfClJSZEFZH/hJAsrAypecXiE9MhTYQOKX3LoP" +
            "3VyIWSkakgc/ScCQEMlJ6S/eZ4j9zLZki1l1gd7r5HvZck08h5oToi+O5BgcWXFuYz78pA6cu+JIHu/9X4kTNWbUN9PJmED3" +
            "Y/K+TQ3AA3kD0EtBB3oY0jz5RQh6n/0PmGE/h2FLnti8eXPT5h2B7nfI95s3P7FkWA4BnNV2CBEG0w2H7xPghn0jREct40bg" +
            "X74fC7f9l+cQYMHjYWKStCYFWvgXDj5uhP1yTjqFjptqweFNNQdP5UwynNXFhUDtJkS8zgz7eVN6xg9tCWziuQOwrsAAKDUH" +
            "1xli/0S3KD+lozUxOAAWm1NI0lWah3OYCfw2LBDF4Xhigbwq4MPZu/QJ8HCXbcR38z3iEvj7uLkW3BpmQtWai7eaMZ4MarpK" +
            "yE9XDeT6yKNPoaYGCzw12pDr6Tv9PUVu1ZMXCnBo1B0AGdyY8pwZq94lO3QSCScRtCvynfxI4txV3UdQbXadPv7rmG0sbKl5" +
            "trBBdJ6t6esjMhh5Qk+ABJ4Yac7zlANZt3jlypV3r3wkcI9H5PuVKxfXQf5AW/Cs3gC4+KxJxz8zD1YH7lGdmXDzba6uAJkU" +
            "nxRI247FymL1gXvUy/cx2+bhWaLPdARI4Ge1hlMn/YxfMhqwVWcAXNxqMu5Sx2+zu4SGD+SIu8yKT3/j94JxvKr8XGo8dZjE" +
            "P7Yjkz/pGFtUfk7/iE6AwI9Oj0J+pGe22+vNX3m7i7pXHF6nK4CLr0egvUlf9B6MJ28Rx3vALnElWQGcEp1rzAPDW9BxXMfB" +
            "5uGcFXWarqb70B5eHYX4pwz7a8lbvDam+AjLC3uoCiCwp7T1Z3Li4bayksgfXPXQyw9dBSX0i0H5IeoAeHiovJT68rDcTT8J" +
            "yHktfIMXqQrg4IulcHGouHnd/627uYKg537SzeqHqv+Yjv/HJdSXw5TdyUt3XRiNofIV+FqqAXXx2uLqy9ioI5hwPTeBh0cx" +
            "FhH+P6Tjn1McvwUNmWWghsgs1QXENJY0P+cXlQoGZXszy0B7yyCSAWBw2jGaAfLwSEVRTBzGdWfcmO5xUWkA7Kfi32fKjdQb" +
            "gF/SFMDFLcVFov9uvJ4CPy0SgtAS4qniOjkw+G14mOr/NBQy/8yyZSuzc8JY+V42ixnHf2f7J+2E9kn7nQXwZxh9ZgD/mUB1" +
            "JUq18ipiKy/o88z+weo1a55asyGAf4N8v2b1D2ZDZHbI2IxS/2YRodtWZ5oARm6h8Nk576MrQw/ZcpaBUp+4eOwcxj/X7G/s" +
            "jf3CW9xcxjeiyCleIo0fr/0cE2DDNSWXUa6JJmr+Pf7fAfmR0F4oob8v9A++nMRLTdbcNtB4X/s5/oOi9vP98f2yn1bgb4nk" +
            "gP6ySZ+IqOj8Vd+v+zIYMnPhjKJBD4dpixct1myLFk/LJ0Dff+Bw0z6pK3uL7My04PxTaKCdnBxCgKb/xmFVMsJAXFXoes6q" +
            "3sW4o93i2DKsb4pS13+24E8w4VthL4HzwnWA2fxVE9s3/DTQhvAdyPT4hcPm3t2priiQ4rbhITPwfQL+PnRCIuPnUP1pJvD/" +
            "+IywH9qwzBR8n4Brwwggx+8cxvcUT1xYMMt1hSn8ntc5LURKyfkTaTuziaM9sXwbymHCxyb2/gQy0aPyJyV6/iqbuIvjj/KH" +
            "lvHK/9XfOZObS3mN51sWCx7O5A8fVskfMlZztDdxeqQmL0xiNqw3J/xpFXg0hE9FYRTXgKnvphLXU/LFzoYfmobvE3BzPgEc" +
            "LkrB2D1F0VnhULHs+V+vXzY0DP6fm4ePwvVm54sIff2i4MKNBV+Oe8I4fqmiH4aYGPL6UaGFMw5jjpo0PUEd3jmUc0Prd4WD" +
            "gvLtZk1PUAV+FnVgKE3PUxEIf4aAOyMmwIa7ooPvFxDMi5QAG+bnVx+YJMA7dWFE61wp0zOt0/Mwwubhe1WRZQelW3oAI4Xv" +
            "q8CrzIpmpZRZsaYIhT9DwIMRqYBdsGChyKTqOKputoNLIiHAhu+qwndzXvqtw92XRKDDNlyJiqz08OTau+9ee1JRZzx8f7Tx" +
            "BKEF9SeEp8j9Z2r9n9auVRwBF7fGDOswZ6fvQVX4T0uybVuKwjOKBDj4U7MqwGz2sqLwC2wbkaoLsdiINsUtWg5+xygBNvyT" +
            "qu462dVdW0ajisS74msGdZjiNji4OL211maLVamXwcBoY/Mwh3M+VY5YJP4s/5Xx+wG9qXmYWfZb6i6/Jn75g38wpAK0HW66" +
            "+KUvfaURFfDrqgipNl38UgWOj+H6KsB4xQFBcDq18UuRXW9gACy4nxTv6uOXt52nTQCHKT2kRK3jXp/Fv8il4PfEoWFc0wZZ" +
            "/A0S+yXgm7L4l2KCNoY/0hwAC5ZQ4PsK84tMVS9nF25Fig1A1/2SFgGMVx4iKK/8xUszc3ua04SE0NPFN7Q8aQv+hsB+Fz/6" +
            "Zm65GGPAvt1B6uqPNAaAsdMOq7PfxZZJUm/66hF8mbDP1cVfarhBFvytOs9cfHtk2Mxvw8RDFALoJRqMVR1VZr+HraPDHRcb" +
            "pp5SdgNd3GlxsuPzbWX2C8+ZUcjv8t1wwnDOpw4As1uU2e/iPxZ2G214TpmAggvQpaWfzVaWV0+0Dgu67dwKmiHOzm5X3msv" +
            "HGLtBYe16tzCOwLsT7mPAXos+FdlT8ivMqEIEIMxHaqVUQI/G8sCh0jBuK/MPCuw+GOxaQlPuc8PhlNKF2xYQWD/q1mwHCY+" +
            "14H42yfOCo7/blRXKUpCkTGrWflWDt6ZqYflMPW4v9sOcf/ZmTnIhscIoTDFibDgQldd1/DytKwyVt6CcdmBiAcGxYa/VDfJ" +
            "2HOOOgE2fI8SdGQqcvzCSCfNwC9lP/2qerWhi0vVq5w5NFH8rQlppDb8RGTwZ5bWOVxMicN+rmyBOIztRHXx6To7i/9nafwy" +
            "DGEZ/OcToglsr1a1QDbcQIq7zs/i/z5m8K9N88/iX0NKPPEN1QGw4D9Jhfkz0vg5THad9OajD4b1ZkJi8FNKLkmsVhYgto8U" +
            "L/1ZxlRbsMovgfanKxdXgW1zbsX8BUxB4P97yuJ/XidSklaPZRjFuP1vaQ8mgbekPpx+mLKAKad1RQtqwTyK+Ht4cEhW0xh8" +
            "9d+3NX+a+uK//7Tu7MtWddFqtV3V8x1teBBpKZvLAodZ+ZRYoybNeqDZ/66nHZG4fOzgD9VcCA6baGmf3MPErHTsNHODLwUe" +
            "dcuig68oyQ+DYW20kfbEV3JHmjHuHzsJc3ZgQuOgiw9PU5kBGNR2UyX1TQhZd5Dmc8hq+r4hgd1jVfBLN4V6tJ6L90srHxbN" +
            "wW3kvStCiMtVFNiffYk7HYSLi0IJkHp9L3kEFDcV2HALeaeGcOMLISznIX2g56kEOPhdFfz+UWp0YRW4EsIo4KzyoKAa0CdV" +
            "5IdrHaskRahxil/cw/uUOPoLGS5Rq7aoGFAGb5HxC6mkHnY9Wtc7lIH6IsZj/0ObwVx8S82D3knF78Pr8v/Etyyffsaw3L2n" +
            "Niyi1srvVJq+7N3Emd7Dkw/OHnfxX/3anz7EyY/f3vBAfTAlMYZ2XpmHu+3+DwCDyoPUMxHeuyDl6D+K6UMI47dlVY/BRtIA" +
            "SMewUgX/GTT3QYjfToCYxXmM+Uc7Cv/0eakOyzIE2OzvSIZZYNsZ/cfPYRztUCIH7+6duyx2XroM0/M+yYSvFtECCewZp1T/" +
            "4tD4j1N5Jn7ckt3/tiA9ABwuI3acGK9S/3LmccptcvIP7OlM/kfcns2f1BMduOPVKvJ/GvFQKOfcbP7hXzL5H/HXWfxTiWZN" +
            "TX/J9jOQf5ufzb9dkv10FtF+7rKUJrB3iGp2WRopY0P3JIuHRBxf51wzreTir1Tgc+KZMg5+P5B/vuSUv4KO2DohkH/+Z+JW" +
            "jjdV/B8O24j4fx6cbC/+hRyAznU5uY9mkmC6uE0Fv0U8WFhg+1k56y8XzP3jiQEHiLOLEqTATnEvkA230+IXB7+Xt/7Fg/7b" +
            "T6j9rlCLv5bQ7uOJAxU5K46WlXNk/VknaHF1YDdU/+TnUmKJl4v3hka/vWz5DxpbZEQxU6n+EUZ10vInwuu+uNCdbH8nIHH6" +
            "7Ryllv8hn8ro4YEzwwmwYdJxj9pp6ZMe+xjQV+mn6m0dHiarMRi7h1o9k7Mu2z8Fph+rKmO98XnpB2mELjqokf5RPKhV+imC" +
            "XGnk4tH5uQ/U8uffvzhBT2l4YpZa/pzB8DbUIACfmZLb4YyXUOec2TbVLQQcXtbJAHno/Nd52f2H9Rtp+w8z/HhZdQHbZsu1" +
            "ar2k33ZjcP+no1Oz6uBy1QVsDl/UO9k/4S4K7r9N6PQl8IvKGwhYrBn1eKa9/zkrPs0x5Q00/vYZ5/OBX9F5y+RQunQeD2QO" +
            "vxBdlLNLNQ5GTuG/MVu/c6NeTy9SNsBZsEDv0QRrs/xfq9fTAsoGOMYqDtPnYDnq3XVQxnxDAHXdGpLoicMVpLOTbfiODts8" +
            "/NUf+CvAACPf0al6dqm1eIyRNs8Hc97zKgAq5r2nA98ThyqJR1dbcJPWFCBR729q2o9aNecu3kTeP8wzxwARCfCyf8ns3zuE" +
            "XANjw/WaBe+e6+oV/Dt4vUYZHre2RXVYSL/zVpZGAQmH+i5PDB584XXVaxXA6CzEG2gO3qJXxMkstmXwJMjFLbpFtBwmD5oE" +
            "SenRP7Tdom9F0ZeeGwwUcNpw/+AQ4OD9JiqYmV+14gwG/OfAyLlRjJdvH3gCHNxezs0UwHOobR1oAhxsNXfKsAWTDgwsAQ7u" +
            "n2TwAAgLxr07kAQ4uGuc0TNoLKh5GxMDBT+B20cZPkLHghFvRHp0V2DacvD1KuMnAHEofxKjPv2qN+p5YkgkD1WEpZ0Dcf5V" +
            "x43RPCKCWTB9F7rRnp/mYss0iOgAMjmbVz2FEWqBv2FlTVWEJ/BJpfr6XozKoZbd7v06RHj+XnIhqOq+boziED7ZZ/d9VcAZ" +
            "RNokd76wKSmoZnkvObLpC9EyP+OPwsIdZinw0e9YCGAzGIDmD/E1Tb66GREjzzcITdcEnj4cefNHee4rSXun+/zxpD1+ZS4M" +
            "hOjkllPAjIbW5EodvazF352FrQ0zkpPLADc/r1Q5//mTPgmOeogvvOSS5Mnn51f6eTIYhMb9iWbstzZ+nJz3nf7PzJ7/YFXZ" +
            "2jZ+a6w/LQ7a01BY8gGX1Vc27OzpVUXXKzYUwpPQU2T2vNMw138yuGUxGMzGk9xjE294fOsHAZSyeZIUfxO9fNv7Pk3Z+1sf" +
            "WzIx++PBbsxKeSwj6hfe27jnYHth/rcf3NN4zzfqR6S8qUHmfK5fYafzxJUTrrh66SPrX9rYtL35QFtPT9uB5u1NG19a/8jS" +
            "q6+YUJnOa9um/IT/B1Kczvg=";
    // ic_tabungan: alfa zlib 4461 byte
    static final String IC_TABUNGAN =
            "eNrVXXt8VcWd/83MuQkE5JmgElYKoVFA0ZVsBR8UWUB8IotScLWKFK3CilSrbLcqRQvWd7urC0JVfFZFP6hlS1GqWNdVPiIi" +
            "IhABASEQniGAkJyZ+e2c+0jOfZw5556Tc+/N/EGSy7n3fn/P+f1+85sZgCwGMZj1o8Pgq2cvWrpy+4FGs27n58veePRfh3S1" +
            "XqcGhQIezAJfOvI3y7ZKTB07Pn1kzMkWCYwUJnhiASub8FptFK4QXAipyJBS/cpF9MW6d6f0tMgsRAos1p/39B4LuhmHmzSk" +
            "MK1Xj7xxmVGAFFACbNzfFD7O01WnmQZuqn9XT24XI7eAVAdg3GcWPg34BAlKCpunFAGlhaQ6579vsR49DaGeWzMGwCgY5nf+" +
            "T4mZdF5Hweu9C8MKlBpctlmpBWY1hMB9k6JvzrvuRB5DNDHroQh+vmPezdiAUz6wmOljKJF9dWaejcCAQdv9MD82TKy/Mq8E" +
            "RGD0YdRpvpRSanVI3goGyR/3Jwgd/NhsIE2tGd+VNwkYcI1W9RX6hoaGRr0RmDgjTwQYMFZFaBre4rMXnFpZ2XfIHKkNKXBa" +
            "XghgMKRBarl/uEv80U91SqYIGJ8HN0qh9y7U+U2Bm9ozRiktYq9oXZQQxwblnADC2q7Seh4LfwmQqJ69rHexAnecTGiulX+B" +
            "i9+34X/B5VGO75LcxkIMJrhNWwLXF8fxv8KP6aM7E3+VUxumpHy/S9AgG3ADieOfGbNT5+RA5TVVuTQBBm+4KL/1v7MTkIqu" +
            "f+j9rVE+S0cNWhnJnQYxGK2Hr/6zdu7gpPe0OeeXK7hOg27PmQAIbbtR6/klbruzGwBpLgrFYpyzHj2KDhKQYt9JufJBDKbr" +
            "2K8oe7SzeoqmOFyLhisc7djEJ3MkAEI61WjYL/DApZA5qGSsZLezAL6vyI0AGPxS4zsl7quCCHGYs0/nGpuZlxMBEFKy1Zn9" +
            "kjcMVWmBw6RHbnNWPCkP98hFPmzAdajj4j12+IQyKwYiCf7/WfvWmbkQAIUVzsUGIauLmv04bYLDrLozgdID6BxKC7mlDZDw" +
            "tX+AcI7nOU5t5qHCUnrmkJFD/7FPUZQYg1ylnTY4XhG+AAy439l6JdZ3J6QJfve58Vr0+rdv7WOR/qI2aDLxlRwoEFvrHPZz" +
            "/KDJBCnpuTnqF2PCOr74YjitTpvNK9fVJWwFonCmpkZrqpjHaFK05/G4jPv2aN25Wqf9MfKvDFsABtyh0QETJyXwE2i/x54d" +
            "R+vO0q0e9FTY+Cm8rbFBE69pxt92W0qILdyK6wK/ZCRUBSLQrkaT9doVwICH8HiWFUVs7B3uFEZhoMZ7Kv5f26T/hHb82POS" +
            "QJMArgpXgQy4QecCTbyFGM2y6vCclclI7/hNfCDcPJLBb/X4F9r4pzR51N+tVz2Xpzm+Fi7/GfxVH/pvK7EZoBUPX/xmI3pe" +
            "mxG4MeTgEz7RhgCWAhvJK2PQf8636HGJQOD2Ev0MRgglQeC3/UZbdONyNUvOw600rMP1Kz14z6gDOqpxQCqFi/LGf6JPoLxe" +
            "Pwlx/A8oSvFZSgjs6pWI3AsB5zoYQKJzokt5J/AdZFCodF0U4lek5S+WTyI37vJAAMfhmfCTaDJdOuzel1bWHdnz3539EkDh" +
            "NFcOyqOXpObuMZmX/9mdAI4XpeO3Vseh9y1LaxNPfd7JpxGoBNaDCphTMuXvSgZPuS6VcbwsDb+lfmPePhZtrDDV7CmP48M+" +
            "ZwkKZ3jRYXyxewYKKIUFbhLgODoFv/LBxZPXJDVWCLG+yJ8GUejnbWF099R2igKaasjsAxcCOF6SjF/9MWpVyiwucXepX/yn" +
            "eZxHsfq2rmm9Sgz6HBYyG/1nULYwbfoTcq3PMJVCH28zqZXh73h4QKqzNmCWW+F0mB2/AUO3pE99Vo3D8On/S/egNwqsCjRf" +
            "Mq59UqcPJWX6HExKex2dwSQz3eSF/PYEn1kCAWMteo3GolWWzb8us0+oDP6o80ESD5Y3P87gTsxQKeMqSWK+J7CP0HtIH80Z" +
            "t98Azdxi5HJ9/Lc10mSZDG7CDMG3ClH8tz4xeBWzSkmE4vYC1jTdUOhxUFfCwtU2+OdnzB0ETvAfY+vT98yYGvG3TV9IgG7S" +
            "KKCJ8xOPEtpuYyZWqRC9nf8c2YCxmGWnklXSPcXmrr/U4ZdN63gM7svIKRMfDJCiUfhBg0sVJD095jaJE60BSfzn+JOUnHgw" +
            "41ShPBTxn6IRiKzTOyCJaUbH5Y02lq13fr/EQyfFJWXAXRnZL/CboiA1OgOecTGAoyrSMpOme479Ek6RQNG3uvLjRwlsxPgi" +
            "4yJD0BqptXCta8bA2v69H95vfRGPiV/yRltSrwKQY7ryy6y4oCj0lw4kBusXolB+WGMApnxMPXTy7SsabbawqNlhGDBJu/Z0" +
            "QZxSg0zN/FxagJc9AUs1vZICh9OI9fn9bvrTZ/XWKzVvjbblexSWO4tP4KbiOKUUXs/8XEqA5MMAyM80a1hY20mBJbHYv8cZ" +
            "5517eldImn4HaqvXj8V1g0D7msxSFo4JsmcP1M15BjXxzYT/M1jToqnd+pdqrEfwf4q/m8EIBysXeF7ACheDZx1V2MSbbdZF" +
            "VcKSlKhGYKJu/U5+klA0A37v8B2B9Ue9e7BTMUpi42ma+nEEzq7XqA/HG+LQCLRx8rItsEZGwSkLlLi9jWNlgESg/07N3Cdk" +
            "U2DDyEinB02cGbTCy+ASR/y1JZC5D8YqAQ3brZu6Od7ZHPu85KSiHN+mQSu8zkmAwLcqLfVNrf8wBaztTK6DL+SORFZFifMc" +
            "I3AXoySoAC50MkOJ9XMHs6YV6+bR+eaNqA2cTJzSzP4ZjmYuJR8TuONY035lvbzmoVHlSR4XLn1mJ7p1K35ZRD01WAj+b0E3" +
            "PlDS54hTHSQ2OR/8+oV7z4l7Q0rno+sSAMcRCb/C4EZtiCVwDgRc5bMya+dFeGFGv76xV9SXEihtFI3SrWD0bHPiVbxB191l" +
            "cegZGmyZjzCmz+MVDY14YRQSgRMPuS38CrmzNJGUM/iZW4pn4uuRYBKgUOlSSVOYLo3jL6t3S9k4jmzKEOgJ26RbicbExUYw" +
            "Agy41rkbMmktWOmPG/7ktoOZHjJsJYGA+ygNeAIb9fjHRUEp/XHBb+JSmnCJyjUc9bLSZOKCYPMwMegSl26YcaSNYRhFrPQo" +
            "6jeRrOuS6NxTqfkSbwWOxqBLxZR0+FxHAMf58Sd/KvVdS3tObfImBvzUY31JJse6/lLJDfpi5nvPLVzw7HOvH9Oxn+Ohc5rT" +
            "Y/IP+71uxpLcHBIsFGXQa5OeAC8rBYeGNLdMMHjXe3lMhULlwaYBBj3XalXIjA4t9/cNbtYCA+7JpjrJcXlAJ8Sg2/subtTF" +
            "i2waYId/mczqw0y8L2AyQ6HoeZ/bB6PT1oc9mgEwqNwvZXYfIAYHJYDAncLfDkKl6E8W2eGXrscsOSFwXduA2YCyuaEbfIhA" +
            "cNx/nW0DLSVtP3QJsU2eZksm3h+44caAznMReXaSVxL7yw9tcTwlxjtaMSZiIp6iQcdPD9y1bq3RrsmGAms+2zbRvrJHIbJI" +
            "Dx+x+o///sAb9SkqxnFp8I4npUNF02u8NlpZvK9/pAxsfGNQvNgF/tGpbawnf/BcigQEXt4CLVvqE8pm1nrodpNWR9+R+ZWQ" +
            "vMzbebmL8hwZqh4zrKLeA8kS4HJNxK8F21vF1CefNH1dtE9BsznAAvnd7N7J3REG9Fqld2Ecb4ciEqtLplaAOV7rXwA0ucsl" +
            "cvEre2M4U7ospbR6R9QvDcuuT9kbYzmwGrcNhtua6mKMDJcpAlhb5MuHEtKtJCkCjLZOnnjNwm326CH6b5xhu5bc1gdS+joU" +
            "1dNMl6DHxBdsC2htd6RoEI71JQAGC1f2Tj5Gg0SLzSXnTnlx1aEkjor6r1+9d1iXqAKQZMsv+xO65YsmziA2Rm1MtYAP/bhQ" +
            "FT4fwr0TUxt9YiQA6dpv7KRp9z8+7+knZt8xefxZ3SL2JjYb8y/Z4u54TXzAjr86xYdK9LP/1oC7sQHxzcq0s1gSfYKpNcTU" +
            "WFH9XTbPy9kRHN+zpQjd61Iic45P+8BP6Bop1ExUd3cJpO9+JYQalr9Tw/pJ06sFlg1P2uGqO/GeuorEom8EpqVSLHFvF2rt" +
            "lKZZ2DGDc6NBj7K8ryaQbJsyowSP+gg9Zisc37IWpRRTIlC+W6Y3BI23c8Wj+jwe44MVDPzvlTS9XUxjOpZ6DX8ni5CD4x/i" +
            "n97ri/QglcvlZ/+oqqpqYL/2Xg8WIsT4OvFBlhw+u6F9tCbhqXChaB29DLM680Xg/40tLSqpmKHvn9ryXxXeCGBQZTtaw6Jg" +
            "y6z+UXQ6RSKxqnrFXWsw2xNr1NOHNmw95lCElzJx0seBn3giILU/wWoXM5dPqYivPaYTofxqTDrlExcfiW9wzi5hELEFcrdm" +
            "HW+zGYX/SQ0ErT8bPrrvwk7NXjQxEuScMGj6skOIWZ11ZI/iPFTmuDxY7j6dEeiUvsAsY7tF9v3liasGlaa+o2PV5Q8urkF0" +
            "OeEr+DDxEfe6FoWBGcs7KnKLvVz7zd8X/G7WPXfcessv7pn14Ny/Ve+Mf3q44KN17+o2rrVpA37uaH+KhowgrZfDBh+joNK1" +
            "rGVVn029rsbDz/gPvzUWX2OAK34CK7Lugysk/EC3oGi9+FXguAdl68UfnX2xNeMfVsDq7wX/pa0c/4RWjn9iq8ZvwK2tHP+0" +
            "Vo7/5lau/9e1cvxXt3L8o1o5/h8XcPjmjp9C34bWHL8R6FDTmvGrsaE1x//KAF4rYAM+w0P+O9v/sb1hD7PCA//HFqr+cLnG" +
            "vT+Xwg8LVf2tA3WZe/2tuEANuBG/6eBhGcPtLKtcj1gBWpgm7j/bS1OWAdcXpgP6eICnnjIKvQpqBj5Sp8bBda+OZx5b4ij9" +
            "uGAEIPFAr46dO3bsaIDnI/kN+EXBGICJi5o2a3ldRqRQcbxQalgcx5EIsUZW6+/vycJQIIG7OmS/p9aAnxTIDGDiH/ysv5N2" +
            "2wqDACkG+OnDNeA3BWHBXP7VVxux1UlRCBYsMp0Z5G0N+/ECEADHT32eZ0FJz8P5F0CmI488C2Be3udgjh/6bmCl5NTjMu/a" +
            "f4H/9kOX42Rywv6XA7SvUlJxTMi8uv76U4L0PzP4fV4twMTbAnUPU9JtrxB51J4VNOhu+On5E4DkR04NeF4roZHVeYuCTJwc" +
            "uPecwRDkMk/wX26B01oZPJUfDeL4VXsa/LRiQk/YlA8NErKub4scVsxgmMy9Bqnc7+IWOuvXOlUv17OwNPHnLXVUMWFkea4J" +
            "MPHXLXfSMiUnbsmpDSvuz2nJg6IpVH2fw0xAwX+0ZS+/NGCMzFkgp0x3dkvf3WnVc83cECAF/qrlrx41VCCUExsWyCeHceei" +
            "Ab/LBQECv788lDPeCYPF4TshIY6PdLwfJ6gX7RR6U6gy3atDO2FfBRIiZAFwnBES92Mm8GS4GmTt4wnxulRKu9RIEaby7w33" +
            "okUDpoYpAI43hXu9BCFtNocnACG/YCFfsBVqY6J1ok3Y19uQrvvDWlYVWF1Mwr5fi8HTYc3CLRryO+InQ0Oaw6TkfcO/X05z" +
            "9GJg9VlFc3BDZ2glaRPn5eKOVwbjw/FAgc4ZyCaV7HvMNZXkphBJJxRI6eFyrQtygZ+A4dkABI8PL+aLRytycT2k+o53XBRI" +
            "4qJnVm/6rs5GZX3NRpd5Q2JtV8jFDbvWvWVu10UPUnJq12PAkGHDR1500YhhFw7s2dWtoVHi7i45wn+3K/6LWLomFwp+Bv+C" +
            "bmdlDlfzHLGOJ04MGikg/Oe7XpOYfsmRUTD4KVS1cvw/cvH/XI7IgH+OG/5ducJ/uiv/B2fA73J0nRDfFecEP5DiL7UnazZa" +
            "cXw61WdpzySQDfhSju7HpnB+nZb/R0dkQMJit9w7j+ryXN1PTmHg4gOOOOqWnJcxDqBw4yeO93XK7+Z39xs9/D8GMwwZ";
    // ic_transport: alfa zlib 3781 byte
    static final String IC_TRANSPORT =
            "eNrtnQt0VMUZgGfm3t28FCJCBMwDrUUEUeKjhQNCgiIBm0oJ7TEFHyAoIFp5aK1WUDgSH8WWeg71WQWCQD2I9BxEQSsiFSg+" +
            "IHqKJhpJqChEQwiQx947M517d/fe2c29N3uzO/s4J3Mgm9zd2fv98/r/+eefuQAISEhm/0csen3v96r6/Z5Ni4YjAGQEUiVJ" +
            "AAx4+AChRsIH/ligX06FBCXQ/y/NGrWKmQyEvbA/mp/pDxBMAXzWTKYepVTBlEtYofTbW/Q3kx7f8zdGT2hYIkyC5zxJLwAC" +
            "PbaHlT0nwY4eSS4AQunvUZ+JTDAmZlX46M50lMwCQBmsN/FVxf+qqKYA64EMk5gePEGVYJdljcjXUFXV4PP/7heFPgmSSAIk" +
            "m0liw3vmKgOflfmu2YN6SFKPQXN26X8GBFiVyTSBxGVEiWvsoX9nl1dRbOAfnGC+M/GgIQCmVeXZzt8TRy07df4jSx/V0tJH" +
            "Vmw7whfzuizWnhBkCbH2ctarfMUc2bbCyDZ/aoI0swSGbDgTOkJis/RXs2Zufpb9utqsgbDR9fTGoQkQQALTW1g5c0k1uDDd" +
            "5wltFAh591HzfZXPR2nLDKECQFlC4ckDZlhp2cCo33Z5OJAEhrVhm48zCaYDT4dbSDEap6y/ZYiCLbWs3vgrO5anBNYZXSA8" +
            "Yewb4uLWbvGz7nlhfVjaWFlN7fApoWNgR35YRIldDkyrKzeG3+OFuzNjIACCeVU2lLYwh7M63pgVQ52TyFbpYC6MemhF4J+0" +
            "Te2YbFHYOPMvq+6IwHvGEGQhtMUt2umWqM09BPJbsG1R2/Cvt+KXwAYHfstKwWfyohVAAldhSl3yv2TN/5JLflYrV0U7sELQ" +
            "45iquuTfas3/pkt+Nvc/O+oeLIGHNEu4Q1Id+PdDi7tC+JEDv/UdHoxer0GEKpqthxnbsaR1QMdmi+AFbU5jlkVqfgzFZsaf" +
            "O+XWsDT91ldstREr5d9Z6a977Ytfoa+wrwxLZbmxMzQ7Jm8VN08MK0xSnRZecBClVRO7KvPRKm/EN45ymhJIXjDwMJsYEmJd" +
            "AYtBGJAHLLEufkLYNPPwQODteA+h0wKmGN7y3z+QVNUw5xjS9Yw4BH+8YqgRoqiqkU27sC0/AW4JdseyN+rbQwueBAu16VqA" +
            "JBh0yCEwtilYVSS0Gtrrt0xOjF9Lu2fW4OGBNKJo8rNHDUMG09a7tAasT4zZL/Nag0MM+8DRZycXjQjmuyQLJMwtJ4Xdt/cy" +
            "JSgAe9ldluW/nFW2m5rXlWW9w8ohgX5diCQzsVniuEajnNlr/eolc+YsWV2vDUnBemm8jk0nuUzJ5NOFHlDUbnRTbj6pGh27" +
            "vRh4k9gLrU0rzVklZkYAMwwwN1OcETouJV2SwQJqN7Fk1xfxXokkXXu5i1ibFqxv35X0+FoNTDjCGnqYYtYuHClJAXytBvr9" +
            "nWheZ2LCswohL/dNkRUwRjlqi0/vr3rS5FDeGJUyC3jaCh4YvGRvW7D82/YuvkzzoICUSbr3sKBo0bInnli2sKggcU7mKGxu" +
            "yHsgU4pe95ojyeNN15PXIyHdk54CDV9bWbHtptp7UnJ2A4j4+VJGdp/8i68YPbG0rLy8rHTi6Csuzu+TncHP55LKbJOC6L2H" +
            "l8z869rNe+qbmlt8nAYjvpbmproPN69deXvJ8N5Bszk5agLqOjWncFbF1ppjYf4/baFCxWH+x2M1WytmFebouholvuyZ0Tn2" +
            "0V0NQU2rEavYmNoG55MsYf97gcsNuyrGehKuFBj9+Q98HvCgqZE5epkgAe/dZw/mJVQpQwTOWdqoOxSIS8+sZhOxPE3LeyUu" +
            "qoaVXHkdtYnWiMi9zMy6+mmJqgIJZFfaruFFWgtMgspzEiKADIb9l6qYRpnY3PhQYQLmBWya0mzvwnWTFHpqQtwFkMGN7a6X" +
            "U2z91e2T4iyADEoUgmmMEibKxLgKIIGrT8cOXxPgzM/i2Ikh6lMbq8YTbEK1feKmB5jNsDU2XZfvxFvjZktIYE6s8TUB5sSp" +
            "BSGY24xJrPkJPhmDaIGI+MHa2Db+YBdYG5d1AASGcYYms/FxVysjNC8zSy+PhwAS4GLZcJiD3E15h+dV6Lo49AAEBrRwU5Pj" +
            "X9fU1DY5rGY7rFifqK2p+brBXJohLQXiK0AGfwgUP5Ni5cgcVmJy3rjX3AqA6cbr8pjKlXJGPkMD5aHQB8RrYSjtC/ReTO8w" +
            "L//ZnQCYPmXmnR3Iq9K9wnUYAhcG1uhU+hbwSJpTCkIZeWvcCIDplzKS/XklD9juLxFCfReIbkASKDdKay6SzVa12o1KU+jL" +
            "ZkuR0T1Gjd4kugfL4PEAqEpLzZvJ8Gl3/BVQNotkUoCfXRbdARB4I3AzlY7j+MFCNzpNpfMAx3+98ZWvCx+AYI3Rfsaa/BKY" +
            "4Y7/Zj7vWKP9VAvuvxCceywwXmM6mmcod8f/az5vcSAvod9lAyi2+15pavwrzcqWwGR3/L/k+UcYKkwtFNuBJVBilBW+jOcv" +
            "dcd/g8mJQKF5fbxo/ukGvzKE57/BHf8Env8yEqiAkH4hZvh8Kmg90PZBPP8Ed/wlPP+QYNiKQpeLHUBlUGnwt0XDP57nH+wz" +
            "+NeK5Udgs037mRhF+xmKDf5NYncyALg/MPyz/juU5/+FO/6JPP8warT/PULHTwjOOm4GoRby/De64y/lx8+rTbvuaKZIAZj6" +
            "ajZD3EbxDL9xx1/G5x0TzEtocy+R/AgUtAT5VVrMM9zsjn+qlf5lX30mTyz/VcTkv5a33+a545/D22/jTH5cKNKCk8GvDMwQ" +
            "HSqD5e7s56U8fym3O69U5AAkM/Vr7qO7jZu/wBfd8T8PufnL7dy+vdtEKgAZ3GFgKnSNEUrIBNnnrv3sMdZ+oZfbWaXQWWL5" +
            "7zOLGbeO0lfR9XX0WW7n7zP80RJaCOzoNmxWzAKR/BK3v5cxNEzr5b/e936XTjhC1EV9/Xl73fwD5fgfE9n+JbCGayaM+NsP" +
            "3l7/2rt7GrviPvzxw3f+sWHH7qP87i+VviiW/22+mZtLMF3xH5qLL53u/Ykd/85QVOLfadYlB65VXpXuFMmPwAciXOc8//si" +
            "9RcE/xHNv1eg/cDM54MUi+TH9BOh5rP3kGj+z2VxFcDM/1rR/DWZIvl7fSea/3/ZIvn7NVEikp/QH88Tx49A3hnR/Cf7ixtA" +
            "EchvFc1/6nyR/APaIufX4vR8CvunRm7b6RNIgfwX+CLkJ6GbniM1MQhtLRDJf6ESGb8OX7Np+ZIFC5Ys31StRmriEdomlH9A" +
            "eyT82hC7a94VhiEGh969k0a0RszKP18kf0Ek/ZfV0bqf+6eVHpn903mGv0oimCETejpX6PjT0ik/IXTPGH3TqTmO61tRx/yb" +
            "dtqRRY8/uac642eNpEI2d3YamxaQBOSKTtsQoU39xPFDkNPQCT+mrVOA//QTKPl3MrAXXQj2c0prJwIQeuxckfZDz3pnAFb/" +
            "xf7zuQL+Ha834B/yXyo+7Sw/pt+cLZI/o9qRn6ht4/0bNLUDJ4sXv7v/0KH97ywulgNblD2gpN0x4BjTQ2ki+aXPHPkVOtuP" +
            "L4H0edyxNVXzMvzTWg+Y6zgKYXoQCl0B+NhJD6n01SD+yI/9+/Qx9u/r/+QavwCy8ykuKt0vdvn6Q4e7E3I8Rw/Bk8FcJSSs" +
            "HrM/5+qONQTPa3AYRVW6W+T8HYH3nc4woffohSyBheGnDGgnEywMvHmv41fsFMkvOZ1BhMnhTE1nSaDM+vzMKZoAEGXV2Yce" +
            "q/Rdsf6rzU6HmDykNREE8xqtdmBj3JintS4ZPGz/HSrdKJZ/le3wwUyvizQ+CVRa82mLu5Im30B7I1ChK8WuXyy25VfpB0DH" +
            "v1Sx7qBsPjNEF8BhEAjUoTj+u235FfqIdmsZrLD7iEL/5P/EMocvmSuW/3aH8p/EShcC9IWdimPKVVNOskOsjXbAglD+aXb8" +
            "hLb/lDUNBAa3EWKnH9oG6x8ZZDsLVWm52PWXa+3uTOjJczQDwykQwh/2AEGvk/bfMkas//wSuwkwoSd66vzlTvw36fw9T9h+" +
            "iW+gWP95X7sJDKb1GTr/TCf+mTp/5rc2XYSZ3zli4x+ym2z5v0nXO+csJ35tdZRZ4fW2/CeyxfKnfWVz65jwsxHKIziAZocN" +
            "Xkz4tZhqwfGTG2wG0JjwK9ZHP8ZSAbwolv850fF794ttP/PF8tvH2caIf5Lo+NVikfxYrPrVFPBFNh6cWPAT2jxAbAA9UwA2" +
            "944FP6Z1XiB6B8xHIvn3icaXwHPWA2gs+BW6Svz+l98TcfzkPtH7XyQwUmT/HS66/JkF+r2lADHgJ/RoT+HdVwKVlg0oBvwK" +
            "WSN+A6e20wKL4cd8VL24FpT2pZX/L3p+TL6Ix9GUNqHO0fOHBEULLH+YediiAqLmx6Q2Iy5HlElgmgVi1Pwq/W2cDiCQ4Dsd" +
            "GaPlV+n2eJ3AwYzQjgcoRMlPcNNP4nYMsQRu6XB4eJT8PtE718LGoJXhAkTH76NPx/MAGihLm8MEiIrfRzdLcX0qFYQZO0Lt" +
            "6Gj4Fbo9Pc6nkCGQ/mbIKl3X+Zk5tTU97keII+B5nl8l7TK/SugLiXiuH9OV8xWzCrrIzwpfWQAScjQoRHqUgEK6zq9Z4h+P" +
            "TNgJfBJIe6ghEFzonl8PUfzhwbQEnoDIWm3e48c1MsWHayPnr8M+/QjHhqfyEvtMTi3Squ/MHac0urrI+Y9of53aPrtv4k9V" +
            "1mPF+k2+b8uBLzIi5c+s/Xzbw1P6g+Q4Exr6IWCupFsWnfKzFpMvcxmTIEHj0OGI+IF+FHGSnUPsPzwsMv7kfRBwpOXfzd/N" +
            "383fzd/N383fzd/N383fzR+bKX2n8XtJzt9p/GSS83cav5rUKYL44SRPjvHbyf8YpM7j55O9AV1q91AJzJ94l8Q9eK3d8/vW" +
            "pMIT2BDMbbQMMCCN58NUeAyYFmNpuX+qLEUegCeD+R1ORGd94t6UeHqivwbu7Lh/cHbKPH5QE+CaT/VCJ/q2KfbzwOgUwtcE" +
            "8M7ab5b/p3empRS+/kgmWLTi7a9aW796a4W2f1kU/v8BNzWznw==";
    // ic_tunai: alfa zlib 3375 byte
    static final String IC_TUNAI =
            "eNrV3X+MFUcdAPCZ3cf94ChcDwT0+FFAyrVwZ/RSbG2wCAFKaltiiaKRtLGWIBGq/Kg2xFCbmFpRiP6htbQIFYzQRgWOtjQh" +
            "Rm2BA0E0KibQOw7uyt3xo3cchbvb3Rlndve9N3tvdmf259u3aY/23nu739n5zO9ZHgBFOVQwcUd3146J5D9K8ciAu1swOVpm" +
            "kf8sxfBnXcIaJv9caijBHDDD1+n91/Gl+pLLgQyY+YEVPk3AB6WWAHL3c+GbCSgtQnk82QSUFCEWTwkScuIpOUJD8ZQYoUI8" +
            "JUWIh6eECPHxlAwhNzwlQsgdT0kQ8sJTAoS88aSekAhPygmJ8aSakAyeFBOSw5NaQrJ4UkpIHk8qCfnBk0JC/vCkjpBfPCkj" +
            "5B9PqggFwZMiQsHwpIZQUDwpIRQcTyoIhcGTAkLh8BSdUFg8RSYUHk9RCUWBp4iEosFTNEJR4SkSoejwFIVQlHiKQChaPIkT" +
            "ihpPwoSix5MooTjwJEgoHjyJEYoLT0KE4sOTCKE48SRAKF48sROKG0/MhOLHEyuhJPDESCgZPLERSgpPTISSwxMLoSTxxEAo" +
            "WTyRE0oaT8SEkscTKaFi4ImQUHHwREYoMTwIxUEoKTyGYf0bMaGk8JDIuy+bf3AJqSnHo+OjC8aNW9SMEe+1jrtTjkfDByvo" +
            "9apO8HPg/OSA4dd3JhH+ID5YDjIQloF5vCJAkrcrzXjM8BVyQQhv7+UJQqg73XjKzPBJ/NXRxS/Gg8wjirsPFfuScyPzI8Jj" +
            "6JpdujTdCBV+k4UHkJ+Vzfzy2z45YjzWbbrR29s3aOaEZoTGQ36W7eOH31UfLR5EXmnZ/o37akePHjdjyeo3WulV9JB4SPgH" +
            "sBZN++WNh9yjI0tHMG+/bc7W8/zWX7bmse8+P3zfD49549Fxz0pyTTWjQnIo5E+ahOVHyCvIL56mPJ7y/fzwO+v9h++FR8dn" +
            "GwBUIfMBqNIkPNyM/VW3sngy0eJ5fxIYVvAhmiB1RZefLHCEX74vuvC98CCjz40jSUHtLm4XUlzzuOHpihgPeWWl+xmJoqeu" +
            "Sxpy4tmfDB7yyt+d9J2HooJPneGFwrv7EjVPxHjoOZd6nzIDxhySSIAhgydIzTPLs89j4ItVEHqeQgXD9uBB4XCluQIkjofm" +
            "+qvCplCBYKcgB5Chz7Fjc7/7UTdbVvxPQuFJFQXs9U4Awj2jrGyMtuYRDdVJb/lzEl0RqGTe9ExALn4PPA2R46HX/WgCgOJT" +
            "KWDUf73aAdNPGSRZWb4vOTw0/utjZOIneVT3oYG8yu+xSvq+yjA1D1T9DtUR7h0tFT9JwJc9BRn42MKRox48HrzmUTL+h+oI" +
            "942Xi5+c8BXP8xFd7e1u81VCPDBDoihb8slsMJJDdYS1OrvaFpfhka3ICDRf2CUoulZvt+H51k3lilyzxdy1R2TLlQqWCk7J" +
            "He8Q+97hq/TF2lV/0fDG/N2XnefR8BrpekEFh4I8kuGJx0RftWRPD3nrd0EG+p3n0fEe6aGoCmb7HlGyzZZSiJ7+6v6ft5E3" +
            "9uP12UD8zDAbuK1KsgDTBPzRZwawzRbk1ZbTv3+KRqFpJPxMkElChO+XzwD4eWwExaOAO4c0ieBjj7/VT6dqENJp+L7xmAUA" +
            "bZVvGKFy3E8C2JonAza2lznyoPbly/T6hjl7sy7/vlm+ZpgNfKFSGlAGrJEayxTgIR2LtRgvYhvYO1rpFBPCQ8Of6fupuWXS" +
            "GaCAabcwkg+/Ph/WWjyAXmOl7ia/yM6dBcVjjzygAqQTcET+gdQuJvx1WDfw1Romp68ZbPjB8NiCHpIuwRnwgiQgptky8RAp" +
            "Ol7O5PQVKyPD4bGudEpVoWz8X5J9ntmJh0LX8VtMG/C6eSIpPIJWR8fflC0BCpgxKFMACvCY5RTfmpJPwKPYqnk2MHi4zZZb" +
            "v4oZfFweL1kEIKjplYh/aM1jz+Hp+TYWgIpz2EASzRaJvKPDexJNx3slMwCCqg5x/GyzxYRPfn+SmevYjAcl8Gj4+IOjqhef" +
            "ECTgSbkEQKD+S9iCsaOtHB67rmnMZ0CjMcji4Y+2NNw03F6H1b0E3ZBbUYAAnhLFzxRdFo8VzebcfYLKadrj9Maj4QP2OuwX" +
            "DK/hq4HPjpEZxxA/7QI/vJonf5mWinwf/9kfifHYywlu65jMVd8Zpigy5fe6d/zcmodJwKJ8Pg8DgtEWCb/Cex2Wfe/rUJwA" +
            "BXxGF9yHzgYXPNZVdjJOoQSe7DrsA55+7FMLa9EMXOnZ/nrhsXrrV/PzHYKhOrsWBSuahe2mhnepokKsgP3ek9leeKx3LIeq" +
            "1AxzHo+1FiXut2v44EjvalSBk2968HFpthxvQYec9YQHnlz4kL+UxvnM6bpsleDS/fmZ51IIv9lyCro5hU2AO578cgINf1Cm" +
            "00U+dW0ZcDekgjtvuJciMR7rEuuZPPZothg8TdKDJoLsl6OASz2kKMp7Xquwrs3W0PUqKIGn3C+ebEuM//eYuezFW43c5hm+" +
            "GI91hUZmokRc85TL4sl9GB+YnZ2bcUw0DXvFK3wZPM4+hGzNo2FfB+1r/2GuGXJGgeah0B0F9X/1vPucmoe7lYj0ISpNQbI1" +
            "zyD2e9CTvvutOxz3f/rWm/7wIA2ZHDkJMOchVFAvgacpQPjY2rdx693nHptWTW7F8JrZq5o+8hhCFHaYkbkDqudD3oc0ex5i" +
            "Zid/uBIKD7Mbi/7s72k5+Y+LPdkkCcOHZvjmzqH2l+ZVV88/WpgAhK/QeYjJF/nhNw8PVvNw9jRpuQtoOpJutvrJW68fWFZj" +
            "/mIEZ8KO9iEyYBc3NsN4ILsO67vm4a5PGuRASLrD/B36q+b1U2l9q9rjjsJPvE1u8WXeWRHuza3Dhrv7wWaYv4fx2c2fNfdN" +
            "QNd+O0J0HqLb4Mdfba3DwsTCz88wZ57v2/1Fug0t13bwxx0aHfe+xgsPUT/WOmx4PD4nCaFy7/qPUzdKvgfI9UPnIVRlUiv/" +
            "L6Q9Vk4/WJ44HmCOfhRmJk8hXVn+uAPhRgDqLvJfem/B2LELjyazR37I2paqMKsrNDULjnCHCxp+kTQBd7nUoLirC2MjWTy8" +
            "BdG6Z0+7xGHgsxV0Sb+NmwAUaOdmgPBdFkbNzuvYJ94e4PcfLCUP09p2xgUuk/BbsH3OMMMhwVcs3tltrw25L3vSBPDLAE4k" +
            "/K7ClUUTPfj0C2dwdm3IddWw294V0las59Dy8zwKKbdKFv3k1X/Tae8JCYZJV+wG24VQgngy4Ae/Jz/p/41c+kaPp5ts+AN4" +
            "d/bDxSDkXBh9GuMXbyMY5vyiVeTG6heSeFun5DcWtSX/HCw7Sfg03Wnf8tsdp7HYjd0vv7JtEjMFkTQhJ55v05GBBUb42Aai" +
            "yRs4/NQ4djNE0oSceNZYAxtDE6M3hzX/3DTT2VAnTciJZ7Xk/nRkuul4aW7G3mvlnNZLjhAHj+RgtO9PX6th+9aOBCRFiItH" +
            "5IbKOrJumjUmc9ve2JZMj9MnHgv9uS3MmMxlZjgJQn7xGHQMcvV3j4wYWmSLQ8gfHnMCSz+8onbImMx9h2xb3H8PkTwey82/" +
            "f9ggcJMgIR94TDeXts0fBgCU3RoSNyFpPAZ10//m12vE6BMkJInHqixPbJjuUVkWg5AUHgt9y5Z75dEnREgGj4m+Z8+jVS6N" +
            "bBEJifGYz9vqf17xiTDBx0VIhMdy85/nZgZCHzshAR6rZ/nyPF7PMg2EPPGY6G/sW1Yd1k1shDzwWJVl89opUbiJiZArHrtn" +
            "+ZN7AleW3P1FERNyw2Oiv7r7oYoI3dC4YbSE+HjsYfiK8ZEGT47bv5Jfmo+CEA+PYxgeIXrz9r+a2xJHCF0I//fgF+CxKstf" +
            "z1cjqiyH7I5qZHdUhiVUgMe88337XIfhERTfE+yG3LsuhvseCCeeAd2sLKdF74apODcgmgNREHLiWYXNYfh9UVaW/Ocj9GgI" +
            "sXgUYj87DI/FDZOAQ2gAPxOekHN5YhM+vHKC3DA8LKDHsaaHJ8SubSnqoi0N8bphCvCYa7RPFZKQ84FXZbivYXjIJmAX1pAW" +
            "jlDBE6OqAhI6VLAYG/ZjGUEJCZ8YjRVQxXmagBCEivv9PyrYQnc+BCckftw45vjvQfZDeYEIFROPteNGOWkuRwUjVPzvH8uA" +
            "Z6ytM0EIFRmP3YfoR9lH83wSKjYeOwHv2JH6JZSO7z+kfQg9Oyvmh1AK8FhNwOir2V1PfgilAo/dh0Babl5SllB6vjxThYvz" +
            "27ZkCaUEjwWospVJgBSh1OCx7vNPmd2TMoTS9eW92T6ENKEU4bG3dJ1igxQRShUeRx9CilD6vjxcAVNvOTZRkgSszT/t6SSU" +
            "Njx2HwI5AJHc2JhNgJNQ6vCY9xg+wURIKXX8amHuuTGWUDq/eZ7OQ1iAzAWemwe+Wu0sH1lCacRjGdmOB5A5UY+PrZ0KCrac" +
            "kQRodCN4OsMHCpzwvunjzI8beXNPGVB3jr7cOiuV4dMSPGn7pe69SyoKHwW0c6D2N52dOyYW7auS/w8QnBKY";

    static String base64For(String resName) {
        if (resName == null) return null;
        switch (resName) {
            case "ic_bank": return IC_BANK;
            case "ic_belanja": return IC_BELANJA;
            case "ic_ewallet": return IC_EWALLET;
            case "ic_makan": return IC_MAKAN;
            case "ic_semua_akun": return IC_SEMUA_AKUN;
            case "ic_tabungan": return IC_TABUNGAN;
            case "ic_transport": return IC_TRANSPORT;
            case "ic_tunai": return IC_TUNAI;
            default: return null;
        }
    }
}
