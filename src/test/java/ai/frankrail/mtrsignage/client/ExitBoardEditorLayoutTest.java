package ai.frankrail.mtrsignage.client;

public final class ExitBoardEditorLayoutTest {
	public static void main(String[] args) {
		int cases = 0;
		for (int width = 320; width <= 1920; width += 8) {
			for (int height = 180; height <= 1080; height += 4) {
				final ExitBoardEditorLayout layout = new ExitBoardEditorLayout(width, height);
				check(layout.listX >= 0 && layout.listX + layout.listWidth <= width, "List fits horizontally");
				check(ExitBoardEditorLayout.LIST_TOP + layout.pageSize * ExitBoardEditorLayout.ROW_HEIGHT <= layout.countY - 8, "Rows do not overlap selected count");
				check(layout.countY + 9 < layout.footerY, "Count does not overlap pagination");
				check(layout.footerY + 20 <= height, "Pagination fits viewport");
				if (height >= 240) { check(layout.pageSize >= 2, "Minimum standard GUI shows multiple rows"); }
				cases++;
			}
		}
		System.out.println("PASS: " + cases + " editor geometries, no footer overlap, minimum GUI shows 2+ rows");
	}

	private static void check(boolean condition, String message) {
		if (!condition) { throw new AssertionError(message); }
	}
}
