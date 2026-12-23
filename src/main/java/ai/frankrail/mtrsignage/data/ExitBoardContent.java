package ai.frankrail.mtrsignage.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Station exits are real children; selecting a letter expands them, never merges their destinations. */
public final class ExitBoardContent {
	public static final class Exit {
		public final String name;
		public final List<String> destinations;

		public Exit(String name, Collection<String> destinations) {
			this.name = name;
			this.destinations = new ArrayList<>(destinations);
		}

		public String selectionLabel() {
			return name + (destinations.isEmpty() ? "" : " — " + String.join(" · ", destinations).replace('|', '/'));
		}
	}

	public static final class Group {
		public final String heading;
		public final List<Exit> exits = new ArrayList<>();

		private Group(String heading) {
			this.heading = heading;
		}

		public int rows() {
			int count = heading.isEmpty() ? 0 : 1;
			for (Exit exit : exits) {
				count += Math.max(1, exit.destinations.size());
			}
			return count;
		}
	}

	public static List<Group> select(List<Exit> available, boolean all, Collection<String> selected) {
		final Map<String, Group> groups = new LinkedHashMap<>();
		for (Exit exit : available) {
			if (exit.name.isEmpty()) {
				continue;
			}
			final String parent = exit.name.substring(0, 1);
			final boolean groupSelected = all || selected.contains(parent);
			if (groupSelected || selected.contains(exit.name)) {
				// Real letter-only exits remain real exits, not duplicate group headings.
				final String heading = groupSelected && exit.name.length() > 1 ? parent : "";
				final String key = heading.isEmpty() ? exit.name : parent;
				groups.computeIfAbsent(key, ignored -> new Group(heading)).exits.add(exit);
			}
		}
		return new ArrayList<>(groups.values());
	}

	private ExitBoardContent() {
	}
}
