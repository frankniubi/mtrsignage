package ai.frankrail.mtrsignage.data;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Selection is independent of the visible page. New boards start with no exits selected. */
public final class ExitBoardSelection {
	private boolean allExits;
	private final Set<String> selectedExits = new LinkedHashSet<>();
	private final Set<String> availableExits = new LinkedHashSet<>();

	public ExitBoardSelection() {
	}

	public ExitBoardSelection(boolean allExits, Collection<String> saved, Collection<String> available) {
		selectedExits.addAll(saved);
		setAllExits(allExits, available);
	}

	public void setAllExits(boolean allExits, Collection<String> available) {
		availableExits.clear();
		availableExits.addAll(available);
		this.allExits = allExits;
		if (allExits) {
			selectedExits.clear();
			selectedExits.addAll(available);
		}
	}

	public void setSelected(String name, boolean checked) {
		allExits = false;
		if (checked) {
			selectedExits.add(name);
		} else {
			if (name.length() > 1) {
				final String parent = name.substring(0, 1);
				if (selectedExits.remove(parent)) {
					for (String child : availableExits) {
						if (child.length() > 1 && child.startsWith(parent) && !child.equals(name)) {
							selectedExits.add(child);
						}
					}
				}
			} else {
				selectedExits.removeIf(child -> child.startsWith(name));
			}
			selectedExits.remove(name);
		}
	}

	public void clear() {
		allExits = false;
		selectedExits.clear();
	}

	public boolean isAllExits() {
		return allExits;
	}

	public boolean isSelected(String name) {
		return allExits || selectedExits.contains(name) || (name.length() > 1 && selectedExits.contains(name.substring(0, 1)));
	}

	public Set<String> getSelectedExits() {
		return Collections.unmodifiableSet(selectedExits);
	}
}
