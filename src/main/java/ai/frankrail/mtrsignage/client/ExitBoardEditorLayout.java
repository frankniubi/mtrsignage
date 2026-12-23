package ai.frankrail.mtrsignage.client;

/** Pure geometry shared by the real editor and its small-window regression tests. */
public final class ExitBoardEditorLayout {
	public static final int ROW_HEIGHT = 28;
	public static final int LIST_TOP = 124;
	public final int listX;
	public final int listWidth;
	public final int pageSize;
	public final int footerY;
	public final int countY;

	public ExitBoardEditorLayout(int width, int height) {
		listWidth = Math.max(120, Math.min(560, width - 32));
		listX = (width - listWidth) / 2;
		footerY = height - 26;
		countY = footerY - 16;
		pageSize = Math.max(0, (countY - 8 - LIST_TOP) / ROW_HEIGHT);
	}
}
