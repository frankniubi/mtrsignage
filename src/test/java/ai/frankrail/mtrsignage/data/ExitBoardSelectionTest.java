package ai.frankrail.mtrsignage.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ExitBoardSelectionTest {
	public static void main(String[] args) {
		final ExitBoardSelection empty = new ExitBoardSelection();
		check(!empty.isAllExits() && empty.getSelectedExits().isEmpty(), "Default is unchecked");
		final List<String> available = Arrays.asList("A1", "北门|North Gate", "B2");
		final ExitBoardSelection fresh = new ExitBoardSelection(false, Collections.emptyList(), available);
		for (String name : available) {
			check(!fresh.isSelected(name), "Available exits must not select themselves by default");
		}
		final ExitBoardSelection saved = new ExitBoardSelection(false, Collections.singletonList("北门|North Gate"), available);
		check(saved.isSelected("北门|North Gate") && !saved.isSelected("A1"), "Restore saved full exit names exactly");
		saved.setAllExits(true, available);
		check(saved.isAllExits() && saved.getSelectedExits().size() == 3, "Explicit select-all works");
		saved.setSelected("A1", false);
		check(!saved.isAllExits() && !saved.isSelected("A1") && saved.isSelected("B2"), "Individual uncheck switches to manual selection");
		saved.setAllExits(false, available);
		check(saved.isSelected("B2"), "Leaving all-exits mode preserves the selection");

		final List<String> many = new ArrayList<>();
		for (int i = 0; i < 100; i++) {
			many.add("A" + i);
		}
		final ExitBoardSelection paged = new ExitBoardSelection(true, Collections.singleton("deleted exit"), many);
		check(paged.isSelected("A0") && paged.isSelected("A99"), "Selection spans every page");
		paged.clear();
		check(!paged.isAllExits() && paged.getSelectedExits().isEmpty(), "Clear-all clears every page and all-exits mode");
		for (String name : many) {
			check(!paged.isSelected(name), "No hidden-page tick survives clear-all");
		}
		final ExitBoardSelection reopened = new ExitBoardSelection(paged.isAllExits(), paged.getSelectedExits(), many);
		check(reopened.getSelectedExits().isEmpty() && !reopened.isAllExits(), "Reopen after clearing must not reselect exits");
		final ExitBoardSelection renamed = new ExitBoardSelection(false, Collections.singleton("deleted exit"), available);
		renamed.clear();
		check(renamed.getSelectedExits().isEmpty(), "Clear stale selections too");
		final ExitBoardSelection grouped = new ExitBoardSelection(false, Collections.singleton("C"), Arrays.asList("C", "C1", "C2", "D", "D1"));
		check(grouped.isSelected("C1") && grouped.isSelected("C2") && !grouped.isSelected("D1"), "Group checks its children");
		grouped.setSelected("C1", false);
		check(!grouped.isSelected("C") && !grouped.isSelected("C1") && grouped.isSelected("C2"), "Child opt-out expands parent into remaining children");
		grouped.setSelected("C", true);
		grouped.setSelected("C", false);
		check(!grouped.isSelected("C1") && !grouped.isSelected("C2"), "Unchecking group clears its explicit and implicit children");
		grouped.setAllExits(true, Arrays.asList("C", "C1", "C2", "D", "D1"));
		grouped.setSelected("C2", false);
		check(!grouped.isAllExits() && grouped.isSelected("C1") && !grouped.isSelected("C2") && grouped.isSelected("D1"), "All-exits child opt-out preserves other groups");
		System.out.println("PASS: default unchecked, saved names, explicit all, manual uncheck, 100-exit clear across pages and reopen");
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
