package ai.frankrail.mtrsignage.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import ai.frankrail.mtrsignage.client.ExitBoardLayout;

public final class ExitBoardContentTest {
	public static void main(String[] args) {
		final List<ExitBoardContent.Exit> exits = Arrays.asList(
				new ExitBoardContent.Exit("C1", Arrays.asList("北门|North Gate", "公园|Park")),
				new ExitBoardContent.Exit("C2", Collections.singletonList("南门|South Gate")),
				new ExitBoardContent.Exit("D1", Collections.emptyList()));
		List<ExitBoardContent.Group> groups = ExitBoardContent.select(exits, false, Collections.singleton("C"));
		check(groups.size() == 1 && groups.get(0).heading.equals("C"), "One C group heading");
		check(groups.get(0).exits.size() == 2, "Selecting C retains C1 and C2");
		check(groups.get(0).exits.get(0).name.equals("C1") && groups.get(0).exits.get(1).name.equals("C2"), "Keep child codes and ordering");
		check(groups.get(0).rows() == 4, "One heading plus every destination without duplicate code rows");
		check(groups.get(0).exits.get(0).destinations.size() == 2, "Do not merge/lossily deduplicate destinations");
		check(exits.get(0).selectionLabel().equals("C1 — 北门/North Gate · 公园/Park"), "Picker shows complete bilingual destination names");
		groups = ExitBoardContent.select(exits, false, Arrays.asList("C", "C1"));
		check(groups.get(0).exits.size() == 2, "Parent and child selection never duplicate children");
		groups = ExitBoardContent.select(exits, false, Collections.singleton("C2"));
		check(groups.size() == 1 && groups.get(0).heading.isEmpty() && groups.get(0).exits.get(0).name.equals("C2"), "Individual child is independent");
		check(ExitBoardContent.select(exits, false, Collections.emptyList()).isEmpty(), "Empty selection stays empty");
		check(ExitBoardContent.select(exits, true, Collections.emptyList()).size() == 2, "All exits keeps groups");
		check(ExitBoardContent.select(exits, false, Collections.singleton("deleted")).isEmpty(), "Ignore stale names");
		groups = ExitBoardContent.select(exits, true, Collections.emptyList());
		for (int width = 1; width <= 12; width++) {
			for (int height = 1; height <= 8; height++) {
				for (boolean header : new boolean[]{false, true}) {
					final ExitBoardLayout layout = new ExitBoardLayout(width - 0.1F, height - 0.1F, header, groups.stream().mapToInt(group -> group.rows() - 1).toArray());
					for (int i = 0; i < groups.size(); i++) {
						check(layout.headerHeight + (layout.rowOf[i] + groups.get(i).rows()) * layout.rowHeight <= height - 0.1F + 0.0001F, "Entire group fits vertically at " + width + "x" + height);
					}
				}
			}
		}
		final ExitBoardSelection saved = new ExitBoardSelection(false, Collections.singleton("C"), Arrays.asList("C", "C1", "C2"));
		check(ExitBoardContent.select(exits, saved.isAllExits(), saved.getSelectedExits()).get(0).exits.size() == 2, "Legacy saved C expands without NBT migration");
		System.out.println("PASS: groups, child identifiers, names, bilingual picker, rows, independent selection, legacy saved C");
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
