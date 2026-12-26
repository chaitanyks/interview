import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.*;
import java.time.Clock;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Was this message really sent by the one who knows the secret? */
class Webhook {
    private final byte[] secret;
    private final Clock clock;
    Webhook(byte[] secret, Clock clock) { this.secret = secret; this.clock = clock; }

    boolean genuine(byte[] body, String time, String signature) throws GeneralSecurityException {
        if (signature == null || time == null || !time.matches("\\d{1,12}")) return false;
        long age = Math.abs(clock.instant().getEpochSecond() - Long.parseLong(time));
        if (age > 300) return false;                 // someone recorded it and sends it again
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        mac.update((time + ".").getBytes(UTF_8));
        String expected = HexFormat.of().formatHex(mac.doFinal(body));  // the bytes just as they came
        return MessageDigest.isEqual(expected.getBytes(UTF_8), signature.getBytes(UTF_8));
    }
}
