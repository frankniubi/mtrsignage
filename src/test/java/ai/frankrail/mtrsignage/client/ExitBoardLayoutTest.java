package ai.frankrail.mtrsignage.client;

import java.util.Random;

/** Dependency-free regression checks; run by Gradle check. */
public final class ExitBoardLayoutTest {
	public static void main(String[] args) {
		verify(1, 1, true, new int[]{12, 1, 0, 6});
		verify(1, 1, false, new int[]{40});
		verify(4, 2, true, new int[]{2, 3, 1, 5, 0});
		verify(1, 8, true, new int[200]);
		verify(1, 1, true, new int[0]);
		final ExitBoardLayout named = new ExitBoardLayout(4, 8, false, new int[]{1, 1});
		check(named.rowOf[1] == 2, "Each exit reserves its own name row before its destination");
		final ExitBoardLayout nameOnly = new ExitBoardLayout(1, 1, false, new int[]{0});
		check(nameOnly.rowHeight > 0, "Exit name remains visible without any destinations");
		// Match the renderer's border and padding: every supported board still has positive content space.
		final ExitBoardLayout framed = new ExitBoardLayout(0.9F, 0.9F, true, new int[]{12, 1, 0, 6});
		for (int i = 0; i < framed.rowOf.length; i++) {
			final int[] counts = {12, 1, 0, 6};
			check(framed.headerHeight + (framed.rowOf[i] + ExitBoardLayout.rowsForExit(counts[i])) * framed.rowHeight <= 0.90001F, "Framed 1x1 board keeps names and all destinations");
		}
		// Reproduce the old failure: a 12-destination exit exceeded the single available row.
		final ExitBoardLayout narrow = new ExitBoardLayout(1, 1, true, new int[]{12});
		check(narrow.rowHeight > 0 && narrow.rowHeight * 13 <= 1 - narrow.headerHeight + 0.00001F, "Oversized exit name and destinations must remain visible");
		check((1 - narrow.headerHeight) * 0.55F - narrow.headerHeight * 0.2F > 0, "One-block header must have positive text width");
		final Random random = new Random(20261003);
		for (int width = 1; width <= 12; width++) {
			for (int height = 1; height <= 8; height++) {
				for (boolean header : new boolean[]{false, true}) {
					for (int iteration = 0; iteration < 50; iteration++) {
						final int[] counts = new int[random.nextInt(128)];
						for (int i = 0; i < counts.length; i++) {
							counts[i] = random.nextInt(64);
						}
						verify(width, height, header, counts);
						verify(width - 0.1F, height - 0.1F, header, counts);
					}
				}
			}
		}
		System.out.println("PASS: 19200 randomized layouts + exit-name rows, framed 1x1, oversized-exit, empty and dense regressions");
	}

	private static void verify(float width, float height, boolean header, int[] counts) {
		final ExitBoardLayout layout = new ExitBoardLayout(width, height, header, counts);
		check(layout.rowHeight > 0 && layout.columnWidth > 0, "Positive dimensions");
		if (header) {
			check(layout.headerHeight > 0 && layout.headerHeight < height, "Header and body both fit");
		}
		for (int i = 0; i < counts.length; i++) {
			check(layout.headerHeight + (layout.rowOf[i] + ExitBoardLayout.rowsForExit(counts[i])) * layout.rowHeight <= height + 0.00001F, "Every name and destination inside board height");
			check((layout.columnOf[i] + 1) * layout.columnWidth <= width + 0.00001F, "Every column inside board width");
			check(layout.columnWidth - layout.rowHeight * 1.3F > 0, "Destination text width never zero");
			if (i > 0 && layout.columnOf[i] == layout.columnOf[i - 1]) {
				check(layout.rowOf[i] >= layout.rowOf[i - 1] + ExitBoardLayout.rowsForExit(counts[i - 1]), "Exit name and destination rows do not overlap");
			}
		}
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
