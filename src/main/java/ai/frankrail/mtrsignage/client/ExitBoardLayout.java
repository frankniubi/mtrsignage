package ai.frankrail.mtrsignage.client;

/** Pure layout arithmetic: keep each exit's name and all destinations, even on a one-block board. */
public final class ExitBoardLayout {
	public final int[] columnOf;
	public final int[] rowOf;
	public final float headerHeight;
	public final float rowHeight;
	public final float columnWidth;

	public ExitBoardLayout(float width, float height, boolean header, int[] destinationCounts) {
		headerHeight = header ? Math.min(0.5F, Math.min(height / 4F, width / 4F)) : 0;
		final float availableHeight = height - headerHeight;
		int rowsAvailable = Math.max(1, (int) Math.floor(availableHeight / 0.5F));
		for (int count : destinationCounts) {
				rowsAvailable = Math.max(rowsAvailable, rowsForExit(count));
		}
		columnOf = new int[destinationCounts.length];
		rowOf = new int[destinationCounts.length];
		int column = 0;
		int row = 0;
		for (int i = 0; i < destinationCounts.length; i++) {
			final int needed = rowsForExit(destinationCounts[i]);
			if (row + needed > rowsAvailable) {
				column++;
				row = 0;
			}
			columnOf[i] = column;
			rowOf[i] = row;
			row += needed;
		}
		columnWidth = (float) width / (column + 1);
		// Reserve positive space for the exit tile AND destination text in every column.
		rowHeight = Math.min(0.5F, Math.min(availableHeight / rowsAvailable, columnWidth / 2));
	}

	public static int rowsForExit(int destinationCount) {
		return 1 + Math.max(0, destinationCount);
	}
}
