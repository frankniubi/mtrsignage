package ai.frankrail.mtrsignage.sign;

import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

import javax.annotation.Nullable;
import java.util.stream.Collectors;

/**
 * Railway sign slots that keep their own line / platform / exit selection instead of the sign-wide {@code selected_ids}.
 * The selection is stored in the slot's per-slot text ({@code custom_text_<i>}) as comma-separated ids.
 */
public final class SlotSigns {

	public static final String LINE = "mtrsignage_line";
	public static final String LINE_FLIPPED = "mtrsignage_line_flipped";
	public static final String PLATFORM = "mtrsignage_platform";
	public static final String PLATFORM_FLIPPED = "mtrsignage_platform_flipped";
	public static final String PLATFORM_ID = "mtrsignage_platform_id";
	public static final String EXIT = "mtrsignage_exit";
	public static final String EXIT_FLIPPED = "mtrsignage_exit_flipped";
	public static final String EXIT_STACK = "mtrsignage_exit_stack";
	public static final String EXIT_STACK_FLIPPED = "mtrsignage_exit_stack_flipped";

	private SlotSigns() {
	}

	public static boolean isSlotSign(@Nullable String signId) {
		return isLine(signId) || isExit(signId) || isPlatformId(signId) || PLATFORM.equals(signId) || PLATFORM_FLIPPED.equals(signId);
	}

	public static boolean isLine(@Nullable String signId) {
		return LINE.equals(signId) || LINE_FLIPPED.equals(signId);
	}

	public static boolean isExit(@Nullable String signId) {
		return EXIT.equals(signId) || EXIT_FLIPPED.equals(signId) || isExitStack(signId);
	}

	public static boolean isExitStack(@Nullable String signId) {
		return EXIT_STACK.equals(signId) || EXIT_STACK_FLIPPED.equals(signId);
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
		} else if (EXIT.equals(signId) || EXIT_STACK.equals(signId)) {
			return "exit_letter";
		} else if (EXIT_FLIPPED.equals(signId) || EXIT_STACK_FLIPPED.equals(signId)) {
			return "exit_letter_flipped";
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
