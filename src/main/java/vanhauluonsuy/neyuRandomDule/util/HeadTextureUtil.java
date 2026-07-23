package vanhauluonsuy.neyuRandomDule.util;

import org.bukkit.Bukkit;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Builds a {@link PlayerProfile} carrying a custom skin from a base64 texture value (e.g. from minecraft-heads.com). */
public final class HeadTextureUtil {

    private static final Pattern URL_PATTERN = Pattern.compile("\"url\"\\s*:\\s*\"(.*?)\"");

    private HeadTextureUtil() {
    }

    /** Decodes a base64 skin-texture value (the kind used by most head-database sites) into a usable profile, or null if invalid. */
    public static PlayerProfile fromBase64(String base64) {
        try {
            String decoded = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
            Matcher matcher = URL_PATTERN.matcher(decoded);
            if (!matcher.find()) return null;

            URL url = new URL(matcher.group(1));
            PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID());
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(url);
            profile.setTextures(textures);
            return profile;
        } catch (Exception ex) {
            return null;
        }
    }
}
