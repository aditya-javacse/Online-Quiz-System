package util;

import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;

public class BCrypt {
    // BCrypt parameters
    private static final int GENSALT_DEFAULT_LOG2_ROUNDS = 10;
    private static final int BCRYPT_SALT_LEN = 16;

    // Blowfish constants
    private static final int P_SZ = 18;
    private static final int S_SZ = 256;

    private static final int[] P_orig = {
        0x243f6a88, 0x85a308d3, 0x13198a2e, 0x03707344,
        0xa4093822, 0x299f31d0, 0x082efa98, 0xec4e6c89,
        0x452821e6, 0x38d01377, 0xbe5466cf, 0x34e90c6c,
        0xc0ac29b7, 0xc97c50dd, 0x3f84d5b5, 0xb5470917,
        0x9216d5d9, 0x8979fb1b
    };

    private static final int[] S_orig = {
        0xd1310ba6, 0x98dfb5ac, 0x2ffd72db, 0xd01adfb7,
        0xb8e1afed, 0x6a267e96, 0xba7c9045, 0xf12c7f99,
        0x24a19947, 0xb3916cf7, 0x0801f2e2, 0x858efc16,
        0x636920d8, 0x71574e69, 0xa458fea3, 0xf4933d7e,
        0x0d95748f, 0x728eb658, 0x718bcd58, 0x82154aee,
        0x7b54a41d, 0xc25a59b5, 0x9c30d539, 0x2af26013,
        0xc5d1b023, 0x286085f0, 0xca417918, 0xb8db38ef,
        0x8e79dcb0, 0x603a180e, 0x6c9e0e8b, 0xb01e8a3e,
        0xd71577c1, 0xbd314b27, 0x78af2fda, 0x55605c60,
        0xe65525f3, 0xaa55ab94, 0x57489862, 0x63e81440,
        0x55ca396a, 0x2aab10b6, 0xb4cc5c34, 0x1141e8ef,
        0xa154865a, 0xae3273ee, 0x7558cd3e, 0xfa64320a,
        0x36244233, 0x0c991130, 0x18b5a22d, 0xe2311660,
        0x0d3f3f27, 0x899870eb, 0x38413f1d, 0x9b54edeb,
        0xcf1b14af, 0x2114690a, 0x7ef9e7a1, 0xfc30610e,
        0x1871950d, 0xfc7d55f0, 0x3d7c2753, 0x3d1b1022,
        0xdd0f4d6e, 0x5467a496, 0xced04ec0, 0x152149a9,
        0x574e447b, 0x91d49b6b, 0x5a18a994, 0x651c6c98,
        0x647a964e, 0x19dfa433, 0x05f8cd6c, 0xf37a32b6,
        0x72c44415, 0x1e36f2cd, 0x0d55a519, 0xc55c7075,
        0xdfb4c4f0, 0xa1213026, 0x86854f74, 0x1a7114c0,
        0xe41ff2dc, 0x17db02d7, 0x1a89c9bc, 0x0d4dc0fa,
        0xc48c0817, 0x5e0f10c1, 0x264be484, 0x9a848cda,
        0x00f135ad, 0xfbe6d649, 0x5e6e30e6, 0x66be7d1e,
        0xf247a3e7, 0xb0e87d15, 0xf620c3d1, 0x54238e87,
        0xc9f945a8, 0xdd7d64bc, 0xec607a75, 0x512de601,
        0xca038166, 0x940e947d, 0x892a0953, 0x2213e433,
        0x56a6240d, 0xaa06085a, 0x25ebecff, 0x2e06180b,
        0xa7f0db4d, 0x486b772b, 0xa6e191ad, 0xa8b6ff9a,
        0xb7eb8f1b, 0xe46312a0, 0x9866fb76, 0x9f538568,
        0x20762cf1, 0x3d3d666d, 0x264f260f, 0xb070775d,
        0xc77c7f1a, 0x053535df, 0xba1965eb, 0x3e404b87,
        0x0874ca2e, 0x19adcca8, 0xc1ff3d93, 0xf20a322a,
        0x6cfb5e7d, 0x8bde63eb, 0x7613531b, 0x1db7f7b7,
        0x367f08d5, 0x95973ad7, 0x5173167f, 0x1a1296c0,
        0x5f9aa99f, 0x464ab9ff, 0xfa2d3c90, 0x8cf210cf,
        0xfd00344d, 0x1e360f08, 0x07f15456, 0x1cfd6750,
        0x83bfad2e, 0x904a4342, 0xd00115fc, 0x9f77f0a8,
        0x059a4bb8, 0x15bf838e, 0x933fb939, 0x3b2ec29b,
        0x3d1b1f6b, 0x81b7e4f9, 0x17c91cfb, 0x5f543e4d,
        0x19dfa547, 0x12c4ca7d, 0xa0840b2e, 0x4461eb8c,
        0x450f3b4d, 0x3454b679, 0xcd6935ca, 0x9d110903,
        0x23eeab78, 0xd587427d, 0xe11124fe, 0x3bab1b45,
        0xdd43f66c, 0xf4943f9a, 0x365440cb, 0x9520ea19,
        0x501b4408, 0xb800778c, 0xf84b25df, 0x6e2dfbdf,
        0x36b04a99, 0xc38db993, 0x6c5dc3a3, 0xab10dc11,
        0x2424cfd2, 0xee7f6fa1, 0xefd34346, 0x6431945c,
        0xfa2d659e, 0xc55c0c97, 0x386d88c0, 0xd0a3904a,
        0x1b19ee7b, 0x06eb321d, 0xea8397a6, 0xa2f10b77,
        0x84fb59b1, 0xbefd9e79, 0xb1b6b553, 0x1a87e596,
        0xb7c8fa17, 0x15c61ef7, 0x76b6ef94, 0x6f91bcbf,
        0xd18685cd, 0x3344e21c, 0x8b3ff519, 0xc2ea8475,
        0x338f0d57, 0x3d0ff588, 0x6d9f582f, 0x16b0a1ca,
        0x33108c4e, 0xa1d579c1, 0x510f2791, 0x74659b86,
        0x19ed4862, 0xb0e78453, 0xb21415df, 0x8e83b4cf,
        0xfa1616c4, 0xb9b87df6, 0x794025fe, 0xdf62b9a7,
        0xc46440c9, 0xbe36f6d8, 0x1ab6e10f, 0x70bb0021,
        0xb8c6dc32, 0x4811a0bb, 0xb15b2cf1, 0x498a442e,
        0xa7f4c029, 0x93309a63, 0xb8e9c104, 0x18f7dbf1,
        0xe6f7b15d, 0x8db0e21a, 0x2e06180a, 0x82db0e2b,
        0x180dc35e, 0x5c4c23db, 0x20556ca8, 0xb33ca71d,
        0x81ee858b, 0xc0d715df, 0xa174ddbc, 0x054f7626,
        0x17cf62c4, 0x8be5fbbe, 0x759fb925, 0x9bca9a55,
        0x6a0a0b2d, 0xd00115fc, 0x403664d3, 0x111c1097,
        0x0446b0b2, 0x6d11f67f, 0xd88876c1, 0x71a28a3f,
        0x0611d2e1, 0x36cfb74a, 0x6d69e4f5, 0xbf02faea,
        0xc0a0047b, 0xff04466b, 0x0d41e7d2, 0x052e7960,
        0x789b70b3, 0xbdc6f494, 0xe11d4e02, 0xba9b6c9b,
        0xde43b0eb, 0xb6552554, 0xab10dc11, 0x0755ee60,
        0x4523c907, 0xdd43f66c, 0xf6be60cb, 0xf6be60ca,
        0xc842ac0c, 0xf4943f9a, 0xf5560b24, 0xe72f3d69,
        0xe6552554, 0x66be7d1e, 0xf4a132eb, 0x5e0f10c1,
        0xdc0f4d6e, 0x4df762ca, 0xced02fc1, 0x1a87e596,
        0x00f135ad, 0x03707344, 0x36244233, 0xa154865a,
        0xcd6935ca, 0x059a4bb8, 0xbd314b27, 0xb8e9c104,
        0x2e06180a, 0x81ee858b, 0xc842ac0c, 0xe6f7b15d,
        0x72c44415, 0xc0ac29b7, 0x1f1f1f1f, 0x00000000,
        0x12c4ca7d, 0x365440cb, 0xdfb4c4f0, 0xc9f945a8,
        0xe41ff2dc, 0x19ed4862, 0x2213e433, 0xa8b6ff9a,
        0x3bab1b45, 0x6e2dfbdf, 0x933fb939, 0xbbefd9e7,
        0x1adb6e10, 0x76b6ef94, 0x111c1097, 0xfd00344d,
        0x36cfb74a, 0x0d3f3f27, 0xd88876c1, 0x501b4408,
        0x83bfad2e, 0xd00115fc, 0x403664d3, 0x0446b0b2,
        0xd18685cd, 0x3344e21c, 0x8b3ff519, 0xc2ea8475,
        0x338f0d57, 0x3d0ff588, 0x6d9f582f, 0x16b0a1ca,
        0x33108c4e, 0xa1d579c1, 0x510f2791, 0x74659b86,
        0x19ed4862, 0xb0e78453, 0xb21415df, 0x8e83b4cf,
        0xfa1616c4, 0xb9b87df6, 0x794025fe, 0xdf62b9a7,
        0xc46440c9, 0xbe36f6d8, 0x1ab6e10f, 0x70bb0021,
        0xb8c6dc32, 0x4811a0bb, 0xb15b2cf1, 0x498a442e,
        0xa7f4c029, 0x93309a63, 0xb8e9c104, 0x18f7dbf1,
        0xe6f7b15d, 0x8db0e21a, 0x2e06180a, 0x82db0e2b,
        0x180dc35e, 0x5c4c23db, 0x20556ca8, 0xb33ca71d,
        0x81ee858b, 0xc0d715df, 0xa174ddbc, 0x054f7626,
        0x17cf62c4, 0x8be5fbbe, 0x759fb925, 0x9bca9a55,
        0x6a0a0b2d, 0xd00115fc, 0x403664d3, 0x111c1097,
        0x0446b0b2, 0x6d11f67f, 0xd88876c1, 0x71a28a3f,
        0x0611d2e1, 0x36cfb74a, 0x6d69e4f5, 0xbf02faea,
        0xc0a0047b, 0xff04466b, 0x0d41e7d2, 0x052e7960,
        0x789b70b3, 0xbdc6f494, 0xe11d4e02, 0xba9b6c9b,
        0xde43b0eb, 0xb6552554, 0xab10dc11, 0x0755ee60,
        0x4523c907, 0xdd43f66c, 0xf6be60cb, 0xf6be60ca,
        0xc842ac0c, 0xf4943f9a, 0xf5560b24, 0xe72f3d69,
        0xe6552554, 0x66be7d1e, 0xf4a132eb, 0x5e0f10c1,
        0xdc0f4d6e, 0x4df762ca, 0xced02fc1, 0x1a87e596,
        0x00f135ad, 0x03707344, 0x36244233, 0xa154865a,
        0xcd6935ca, 0x059a4bb8, 0xbd314b27, 0xb8e9c104,
        0x2e06180a, 0x81ee858b, 0xc842ac0c, 0xe6f7b15d,
        0x72c44415, 0xc0ac29b7, 0x1f1f1f1f, 0x00000000
    };

    // Base64 mapping for bcrypt format
    private static final char[] base64_code = {
        '.', '/', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
        'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V',
        'W', 'X', 'Y', 'Z', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h',
        'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
        'u', 'v', 'w', 'x', 'y', 'z', '0', '1', '2', '3', '4', '5',
        '6', '7', '8', '9'
    };

    private static final byte[] index_64 = new byte[128];
    static {
        for (int i = 0; i < index_64.length; i++) {
            index_64[i] = -1;
        }
        for (int i = 0; i < base64_code.length; i++) {
            index_64[base64_code[i]] = (byte) i;
        }
    }

    private int[] P;
    private int[] S;

    private static void encode_base64(byte[] d, int len, StringBuilder rs) {
        int off = 0;
        int c1, c2;

        if (len <= 0 || len > d.length)
            throw new IllegalArgumentException("Invalid len");

        while (off < len) {
            c1 = d[off++] & 0xff;
            rs.append(base64_code[(c1 >> 2) & 0x3f]);
            c1 = (c1 & 0x03) << 4;
            if (off >= len) {
                rs.append(base64_code[c1 & 0x3f]);
                break;
            }
            c2 = d[off++] & 0xff;
            c1 |= (c2 >> 4) & 0x0f;
            rs.append(base64_code[c1 & 0x3f]);
            c1 = (c2 & 0x0f) << 2;
            if (off >= len) {
                rs.append(base64_code[c1 & 0x3f]);
                break;
            }
            c2 = d[off++] & 0xff;
            c1 |= (c2 >> 6) & 0x03;
            rs.append(base64_code[c1 & 0x3f]);
            rs.append(base64_code[c2 & 0x3f]);
        }
    }

    private static byte char_64(char x) {
        if (x < 0 || x >= index_64.length)
            return -1;
        return index_64[x];
    }

    private static byte[] decode_base64(String s, int maxolen) {
        byte[] dest = new byte[maxolen];
        int off = 0;
        int slen = s.length();
        int olen = 0;
        while (off < slen && olen < maxolen) {
            char c1 = s.charAt(off++);
            char c2 = s.charAt(off++);
            if (char_64(c1) == -1 || char_64(c2) == -1)
                break;
            dest[olen++] = (byte) ((char_64(c1) << 2) | ((char_64(c2) & 0x30) >> 4));
            if (olen >= maxolen || off >= slen)
                break;
            char c3 = s.charAt(off++);
            if (char_64(c3) == -1)
                break;
            dest[olen++] = (byte) (((char_64(c2) & 0x0f) << 4) | ((char_64(c3) & 0x3c) >> 2));
            if (olen >= maxolen || off >= slen)
                break;
            char c4 = s.charAt(off++);
            if (char_64(c4) == -1)
                break;
            dest[olen++] = (byte) (((char_64(c3) & 0x03) << 6) | char_64(c4));
        }
        return dest;
    }

    private static int stream_to_word(byte[] data, int[] off) {
        int word;
        word = (data[off[0]++] & 0xff) << 24;
        word |= (data[off[0]++] & 0xff) << 16;
        word |= (data[off[0]++] & 0xff) << 8;
        word |= (data[off[0]++] & 0xff);
        return word;
    }

    private void encipher(int[] lr, int off) {
        int i, tmp;
        int l = lr[off];
        int r = lr[off + 1];

        for (i = 0; i < 16; i++) {
            l ^= P[i];
            tmp = S[(l >>> 24) & 0xff];
            tmp += S[256 + ((l >>> 16) & 0xff)];
            tmp ^= S[512 + ((l >>> 8) & 0xff)];
            tmp += S[768 + (l & 0xff)];
            r ^= tmp;
            tmp = l;
            l = r;
            r = tmp;
        }

        tmp = l;
        l = r;
        r = tmp;

        lr[off] = l ^ P[16];
        lr[off + 1] = r ^ P[17];
    }

    private void key(byte[] key) {
        int i, j = 0;
        int[] lr = {0, 0};
        int plen = P.length;
        int slen = S.length;
        int keylen = key.length;

        for (i = 0; i < plen; i++) {
            int word = 0;
            for (int k = 0; k < 4; k++) {
                word = (word << 8) | (key[j] & 0xff);
                j = (j + 1) % keylen;
            }
            P[i] ^= word;
        }

        for (i = 0; i < plen; i += 2) {
            encipher(lr, 0);
            P[i] = lr[0];
            P[i + 1] = lr[1];
        }

        for (i = 0; i < slen; i += 2) {
            encipher(lr, 0);
            S[i] = lr[0];
            S[i + 1] = lr[1];
        }
    }

    private void ekskey(byte[] data, byte[] key) {
        int i, j = 0, k = 0;
        int[] lr = {0, 0};
        int plen = P.length;
        int slen = S.length;
        int keylen = key.length;
        int datalen = data.length;

        for (i = 0; i < plen; i++) {
            int word = 0;
            for (int m = 0; m < 4; m++) {
                word = (word << 8) | (key[j] & 0xff);
                j = (j + 1) % keylen;
            }
            P[i] ^= word;
        }

        int[] data_off = {0};
        int[] lr2 = {0, 0};

        for (i = 0; i < plen; i += 2) {
            int[] temp_off = { (i * 4) % datalen };
            lr[0] ^= stream_to_word(data, temp_off);
            temp_off[0] = ((i + 1) * 4) % datalen;
            lr[1] ^= stream_to_word(data, temp_off);
            encipher(lr, 0);
            P[i] = lr[0];
            P[i + 1] = lr[1];
        }

        for (i = 0; i < slen; i += 2) {
            int[] temp_off = { (i * 4) % datalen };
            lr[0] ^= stream_to_word(data, temp_off);
            temp_off[0] = ((i + 1) * 4) % datalen;
            lr[1] ^= stream_to_word(data, temp_off);
            encipher(lr, 0);
            S[i] = lr[0];
            S[i + 1] = lr[1];
        }
    }

    private byte[] crypt_raw(byte[] password, byte[] salt, int log_rounds) {
        int rounds = 1 << log_rounds;
        P = new int[P_SZ];
        S = new int[S_SZ * 4];
        System.arraycopy(P_orig, 0, P, 0, P_SZ);
        System.arraycopy(S_orig, 0, S, 0, S_orig.length);

        ekskey(salt, password);

        for (int i = 0; i < rounds; i++) {
            key(password);
            key(salt);
        }

        // 64-bit blowfish ciphertext blocks for testing BCrypt compatibility
        int[] lr = {
            0x244f7269, 0x67696e61, // "Orignl"
            0x6c205375, 0x626b6579, // "l Subkey"
            0x2042696c, 0x61746572  // " Bilater"
        };

        for (int i = 0; i < 64; i++) {
            for (int j = 0; j < lr.length; j += 2) {
                encipher(lr, j);
            }
        }

        byte[] ret = new byte[lr.length * 4];
        int off = 0;
        for (int i = 0; i < lr.length; i++) {
            ret[off++] = (byte) ((lr[i] >> 24) & 0xff);
            ret[off++] = (byte) ((lr[i] >> 16) & 0xff);
            ret[off++] = (byte) ((lr[i] >> 8) & 0xff);
            ret[off++] = (byte) (lr[i] & 0xff);
        }
        return ret;
    }

    public static String hashpw(String password, String salt) {
        byte[] passwordb;
        try {
            passwordb = (password + (salt.charAt(2) == 'a' ? "\000" : "")).getBytes("UTF-8");
        } catch (UnsupportedEncodingException uee) {
            passwordb = (password + (salt.charAt(2) == 'a' ? "\000" : "")).getBytes();
        }

        int log_rounds = Integer.parseInt(salt.substring(4, 6));
        String real_salt = salt.substring(7, 29);
        byte[] saltb = decode_base64(real_salt, BCRYPT_SALT_LEN);

        BCrypt B = new BCrypt();
        byte[] hashed = B.crypt_raw(passwordb, saltb, log_rounds);

        StringBuilder rs = new StringBuilder();
        rs.append("$2a$");
        if (log_rounds < 10)
            rs.append("0");
        rs.append(log_rounds);
        rs.append("$");
        encode_base64(saltb, BCRYPT_SALT_LEN, rs);
        encode_base64(hashed, hashed.length - 1, rs);
        return rs.toString();
    }

    public static String gensalt(int log_rounds) {
        SecureRandom sr = new SecureRandom();
        byte[] rnd = new byte[BCRYPT_SALT_LEN];
        sr.nextBytes(rnd);
        StringBuilder rs = new StringBuilder();
        rs.append("$2a$");
        if (log_rounds < 10)
            rs.append("0");
        rs.append(log_rounds);
        rs.append("$");
        encode_base64(rnd, BCRYPT_SALT_LEN, rs);
        return rs.toString();
    }

    public static String gensalt() {
        return gensalt(GENSALT_DEFAULT_LOG2_ROUNDS);
    }

    public static boolean checkpw(String plaintext, String hashed) {
        try {
            return hashed.equals(hashpw(plaintext, hashed));
        } catch (Exception e) {
            return false;
        }
    }
}
