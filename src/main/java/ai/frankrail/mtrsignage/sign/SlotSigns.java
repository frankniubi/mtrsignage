package ai.frankrail.mtrsignage.sign;

import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

import javax.annotation.Nullable;
import java.util.stream.Collectors;

/**
 * Railway sign slots that keep their own line / platform selection instead of the sign-wide {@code selected_ids}.
 * The selection is stored in the slot's per-slot text ({@code custom_text_<i>}) as comma-separated ids.
 */
public final class SlotSigns {

	public static final String LINE = "mtrsignage_line";
	public static final String LINE_FLIPPED = "mtrsignage_line_flipped";
	public static final String PLATFORM = "mtrsignage_platform";
	public static final String PLATFORM_FLIPPED = "mtrsignage_platform_flipped";
	public static final String PLATFORM_ID = "mtrsignage_platform_id";

	private SlotSigns() {
	}

	public static boolean isSlotSign(@Nullable String signId) {
		return LINE.equals(signId) || LINE_FLIPPED.equals(signId) || PLATFORM.equals(signId) || PLATFORM_FLIPPED.equals(signId) || PLATFORM_ID.equals(signId);
	}

	public static boolean isLine(@Nullable String signId) {
		return LINE.equals(signId) || LINE_FLIPPED.equals(signId);
	}

	public static boolean isPlatformId(@Nullable String signId) {
		return PLATFORM_ID.equals(signId);
	}

	/**
	 * The original MTR sign that draws this slot with the slot's own ids, or {@code null} when the slot draws itself.
	 */
	@Nullable
	public static String vanillaSignId(@Nullable String signId) {
		if (LINE.equals(signId)) {
			return "line";
		} else if (LINE_FLIPPED.equals(signId)) {
			return "line_flipped";
		} else if (PLATFORM.equals(signId)) {
			return "platform";
		} else if (PLATFORM_FLIPPED.equals(signId)) {
			return "platform_flipped";
		} else {
			return null;
		}
	}

	public static LongAVLTreeSet parseIds(@Nullable String text) {
		final LongAVLTreeSet ids = new LongAVLTreeSet();
		if (text != null) {
			for (final String part : text.split(",")) {
				try {
					ids.add(Long.parseLong(part.trim()));
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return ids;
	}

	public static String formatIds(LongAVLTreeSet ids) {
		return ids.longStream().mapToObj(Long::toString).collect(Collectors.joining(","));
	}
}
