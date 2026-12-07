package id.ac.unhasy.siakad.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hash kata sandi PBKDF2 dengan salt acak. Format simpan: salt:hash (Base64). */
final class KataSandi {
    private static final int ITERASI = 120_000;

    private KataSandi() { }

    static String hash(String sandi) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder b64 = Base64.getEncoder();
        return b64.encodeToString(salt) + ":" + b64.encodeToString(turunkan(sandi, salt));
    }

    static boolean cocok(String sandi, String tersimpan) {
        String[] bagian = tersimpan.split(":");
        Base64.Decoder b64 = Base64.getDecoder();
        return MessageDigest.isEqual(b64.decode(bagian[1]), turunkan(sandi, b64.decode(bagian[0])));
    }

    private static byte[] turunkan(String sandi, byte[] salt) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(sandi.toCharArray(), salt, ITERASI, 256)).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Hash kata sandi gagal", ex);
        }
    }
}
