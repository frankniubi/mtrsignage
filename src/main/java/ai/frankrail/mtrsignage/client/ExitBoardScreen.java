package ai.frankrail.mtrsignage.client;

import ai.frankrail.mtrsignage.block.BlockExitBoard;
import ai.frankrail.mtrsignage.packet.PacketUpdateExitBoard;
import ai.frankrail.mtrsignage.data.ExitBoardSelection;
import ai.frankrail.mtrsignage.data.ExitBoardContent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.tooltip.Tooltip;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.ClickableWidget;
import org.mtr.mapping.holder.Text;
import org.mtr.mapping.mapper.ButtonWidgetExtension;
import org.mtr.mapping.mapper.CheckboxWidgetExtension;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mapping.mapper.GuiDrawing;
import org.mtr.mapping.mapper.TextHelper;
import org.mtr.mod.client.IDrawing;
import org.mtr.mod.data.IGui;
import org.mtr.mod.screen.MTRScreenBase;
import org.mtr.mapping.mapper.TextFieldWidgetExtension;
import org.mtr.mapping.tool.TextCase;
import org.mtr.mod.InitClient;
import org.mtr.mod.screen.EditStationScreen;
import org.mtr.core.data.Station;
import java.util.ArrayList;
import java.util.List;

public class ExitBoardScreen extends MTRScreenBase implements IGui {

	private final BlockPos blockPos;
	private int boardWidth;
	private int boardHeight;
	private final ButtonWidgetExtension buttonWidthMinus;
	private final ButtonWidgetExtension buttonWidthPlus;
	private final ButtonWidgetExtension buttonHeightMinus;
	private final ButtonWidgetExtension buttonHeightPlus;
	private final CheckboxWidgetExtension checkboxHeader;
	private final CheckboxWidgetExtension checkboxAllExits;
	private final ButtonWidgetExtension buttonClearExits;
	private final TextFieldWidgetExtension headerText;
	private final List<String> exits = new ArrayList<>();
	private final Map<String, String> exitLabels = new LinkedHashMap<>();
	private final ExitBoardSelection selection;
	private final List<CheckboxWidgetExtension> exitCheckboxes = new ArrayList<>();
	private int page;
	private int pageSize;
	private ExitBoardEditorLayout editorLayout;
	private final ButtonWidgetExtension buttonPrevious;
	private final ButtonWidgetExtension buttonNext;
	private static final int BUTTON = 20;
	private static final int LABEL_WIDTH = 140;
	private static final int EXIT_TOP = ExitBoardEditorLayout.LIST_TOP;
	private static final int EXIT_ROW = ExitBoardEditorLayout.ROW_HEIGHT;

	public ExitBoardScreen(BlockPos blockPos, BlockExitBoard.BlockEntity blockEntity) {
		super();
		this.blockPos = blockPos;
		boardWidth = blockEntity.getBoardWidth();
		boardHeight = blockEntity.getBoardHeight();
		buttonWidthMinus = new ButtonWidgetExtension(0, 0, BUTTON, BUTTON, "-", button -> boardWidth = Math.max(1, boardWidth - 1));
		buttonWidthPlus = new ButtonWidgetExtension(0, 0, BUTTON, BUTTON, "+", button -> boardWidth = Math.min(BlockExitBoard.MAX_WIDTH, boardWidth + 1));
		buttonHeightMinus = new ButtonWidgetExtension(0, 0, BUTTON, BUTTON, "-", button -> boardHeight = Math.max(1, boardHeight - 1));
		buttonHeightPlus = new ButtonWidgetExtension(0, 0, BUTTON, BUTTON, "+", button -> boardHeight = Math.min(BlockExitBoard.MAX_HEIGHT, boardHeight + 1));
		checkboxHeader = new CheckboxWidgetExtension(0, 0, 0, BUTTON, true, checked -> {
		});
		checkboxHeader.setMessage2(new Text(TextHelper.translatable("gui.mtrsignage.exit_board.header").data));
		// The constructor argument controls label visibility, NOT the initial checked state.
		checkboxHeader.setChecked(blockEntity.getShowHeader());
		headerText = new TextFieldWidgetExtension(0, 0, 200, BUTTON, BlockExitBoard.BlockEntity.MAX_TEXT_LENGTH, TextCase.DEFAULT, null, BlockExitBoard.BlockEntity.DEFAULT_HEADER);
		headerText.setText2(blockEntity.getHeaderText());
		final Station station = InitClient.findStation(blockPos);
		if (station != null) {
			EditStationScreen.getStationExits(station, true).forEach(exit -> {
				if (!exit.getName().isEmpty() && !exits.contains(exit.getName()) && exits.size() < BlockExitBoard.BlockEntity.MAX_EXITS) {
					exits.add(exit.getName());
					exitLabels.put(exit.getName(), new ExitBoardContent.Exit(exit.getName(), exit.getDestinations()).selectionLabel());
				}
			});
			for (String name : exits) {
				if (name.length() == 1) {
					final List<String> children = new ArrayList<>();
					for (String child : exits) {
						if (child.length() > 1 && child.startsWith(name)) {
							children.add(child);
						}
					}
					if (!children.isEmpty()) {
						exitLabels.put(name, name + " — " + String.join(", ", children));
					}
				}
			}
		}
		selection = new ExitBoardSelection(blockEntity.getAllExits(), blockEntity.getSelectedExits(), exits);
		checkboxAllExits = new CheckboxWidgetExtension(0, 0, 200, BUTTON, true, checked -> {
			selection.setAllExits(checked, exits);
			refreshExits();
		});
		checkboxAllExits.setMessage2(new Text(TextHelper.translatable("gui.mtrsignage.exit_board.all_exits").data));
		checkboxAllExits.setChecked(selection.isAllExits());
		buttonClearExits = new ButtonWidgetExtension(0, 0, 80, BUTTON, TextHelper.translatable("gui.mtrsignage.exit_board.clear_exits"), button -> {
			selection.clear();
			checkboxAllExits.setChecked(false);
			refreshExits();
		});
		buttonPrevious = new ButtonWidgetExtension(0, 0, 40, BUTTON, "<", button -> {
			page = Math.max(0, page - 1);
			refreshExits();
		});
		buttonNext = new ButtonWidgetExtension(0, 0, 40, BUTTON, ">", button -> {
			page = Math.min(getLastPage(), page + 1);
			refreshExits();
		});
		buttonPrevious.setTooltip(Tooltip.of(TextHelper.translatable("gui.mtrsignage.exit_board.previous").data));
		buttonNext.setTooltip(Tooltip.of(TextHelper.translatable("gui.mtrsignage.exit_board.next").data));
		headerText.setTooltip(Tooltip.of(TextHelper.translatable("gui.mtrsignage.exit_board.header_text").data));
	}

	@Override
	protected void init2() {
		super.init2();
		editorLayout = new ExitBoardEditorLayout(width, height);
		final int startX = editorLayout.listX;
		final int widthCenter = startX + editorLayout.listWidth / 4;
		final int heightCenter = startX + editorLayout.listWidth * 3 / 4;
		IDrawing.setPositionAndWidth(buttonWidthMinus, widthCenter - 30, 34, BUTTON);
		IDrawing.setPositionAndWidth(buttonWidthPlus, widthCenter + 10, 34, BUTTON);
		IDrawing.setPositionAndWidth(buttonHeightMinus, heightCenter - 30, 34, BUTTON);
		IDrawing.setPositionAndWidth(buttonHeightPlus, heightCenter + 10, 34, BUTTON);
		IDrawing.setPositionAndWidth(checkboxHeader, startX, 60, 136);
		addChild(new ClickableWidget(buttonWidthMinus));
		addChild(new ClickableWidget(buttonWidthPlus));
		addChild(new ClickableWidget(buttonHeightMinus));
		addChild(new ClickableWidget(buttonHeightPlus));
		addChild(new ClickableWidget(checkboxHeader));
		IDrawing.setPositionAndWidth(headerText, startX + 140, 60, editorLayout.listWidth - 140);
		IDrawing.setPositionAndWidth(checkboxAllExits, startX, 86, 140);
		IDrawing.setPositionAndWidth(buttonClearExits, startX + editorLayout.listWidth - 80, 86, 80);
		addChild(new ClickableWidget(headerText));
		addChild(new ClickableWidget(checkboxAllExits));
		addChild(new ClickableWidget(buttonClearExits));
		exitCheckboxes.clear();
		pageSize = editorLayout.pageSize;
		final int listX = editorLayout.listX;
		for (int i = 0; i < pageSize; i++) {
			final int slot = i;
			final CheckboxWidgetExtension checkbox = new CheckboxWidgetExtension(listX, EXIT_TOP + i * EXIT_ROW, getListWidth(), EXIT_ROW, false, checked -> {
				final int index = page * pageSize + slot;
				if (index < exits.size()) {
					selection.setSelected(exits.get(index), checked);
					checkboxAllExits.setChecked(false);
					refreshExits();
				}
			});
			exitCheckboxes.add(checkbox);
			addChild(new ClickableWidget(checkbox));
		}
		IDrawing.setPositionAndWidth(buttonPrevious, startX, editorLayout.footerY, 40);
		IDrawing.setPositionAndWidth(buttonNext, startX + editorLayout.listWidth - 40, editorLayout.footerY, 40);
		addChild(new ClickableWidget(buttonPrevious));
		addChild(new ClickableWidget(buttonNext));
		refreshExits();
	}

	private void refreshExits() {
		page = Math.min(page, getLastPage());
		buttonPrevious.active = page > 0 && pageSize > 0;
		buttonNext.active = page < getLastPage() && pageSize > 0;
		for (int i = 0; i < exitCheckboxes.size(); i++) {
			final int index = page * pageSize + i;
			final CheckboxWidgetExtension checkbox = exitCheckboxes.get(i);
			checkbox.visible = index < exits.size();
			if (index < exits.size()) {
				final String name = exits.get(index);
				final int indent = name.length() > 1 ? 16 : 0;
				IDrawing.setPositionAndWidth(checkbox, editorLayout.listX + indent, EXIT_TOP + i * EXIT_ROW, getListWidth() - indent);
				checkbox.setMessage2(new Text(TextHelper.literal(getExitLabel(name)).data));
				checkbox.setTooltip(Tooltip.of(net.minecraft.text.Text.literal(getExitLabel(name))));
				checkbox.setChecked(selection.isSelected(name));
			}
		}
	}

	private int getListWidth() {
		return editorLayout.listWidth;
	}

	private int getLastPage() {
		return Math.max(0, (exits.size() - 1) / Math.max(1, pageSize));
	}

	private String getExitLabel(String name) {
		if (name.length() != 1) { return exitLabels.get(name); }
		int total = 0;
		int selected = 0;
		for (String child : exits) {
			if (child.length() > 1 && child.startsWith(name)) {
				total++;
				if (selection.isSelected(child)) { selected++; }
			}
		}
		return exitLabels.get(name) + (total == 0 ? "" : "  (" + selected + "/" + total + ")");
	}

	@Override
	public void tick2() {
		super.tick2();
		headerText.tick2();
	}

	@Override
	public void render(GraphicsHolder graphicsHolder, int mouseX, int mouseY, float delta) {
		renderBackground(graphicsHolder);
		final int startX = editorLayout.listX;
		final int widthCenter = startX + getListWidth() / 4;
		final int heightCenter = startX + getListWidth() * 3 / 4;
		graphicsHolder.drawCenteredText(TextHelper.translatable("gui.mtrsignage.exit_board.title"), width / 2, 8, ARGB_WHITE);
		graphicsHolder.drawCenteredText(TextHelper.translatable("gui.mtrsignage.exit_board.width"), widthCenter, 22, ARGB_WHITE);
		graphicsHolder.drawCenteredText(TextHelper.translatable("gui.mtrsignage.exit_board.height"), heightCenter, 22, ARGB_WHITE);
		graphicsHolder.drawCenteredText(String.valueOf(boardWidth), widthCenter, 40, ARGB_WHITE);
		graphicsHolder.drawCenteredText(String.valueOf(boardHeight), heightCenter, 40, ARGB_WHITE);
		if (exits.isEmpty()) {
			graphicsHolder.drawCenteredText(TextHelper.translatable("gui.mtrsignage.exit_board.no_exits"), width / 2, EXIT_TOP, ARGB_WHITE);
		}
		final String hint = TextHelper.translatable("gui.mtrsignage.exit_board.group_hint").data.getString();
		final List<String> hintLines = wrapLabel(hint, getListWidth());
		graphicsHolder.drawCenteredText(hintLines.isEmpty() ? "" : hintLines.get(0), width / 2, 110, 0xFFBBBBBB);
		int total = 0;
		int selected = 0;
		for (String name : exits) {
			if (name.length() > 1) {
				total++;
				if (selection.isSelected(name)) { selected++; }
			}
		}
		graphicsHolder.drawCenteredText(TextHelper.translatable("gui.mtrsignage.exit_board.selected_count", selected, total), width / 2, editorLayout.countY, 0xFFBBBBBB);
		graphicsHolder.drawCenteredText((page + 1) + " / " + (getLastPage() + 1), width / 2, editorLayout.footerY + 6, ARGB_WHITE);
		final GuiDrawing drawing = new GuiDrawing(graphicsHolder);
		drawing.beginDrawingRectangle();
		for (int i = 0; i < exitCheckboxes.size(); i++) {
			final int index = page * pageSize + i;
			if (index < exits.size() && exits.get(index).length() == 1) {
				drawing.drawRectangle(startX - 2, EXIT_TOP + i * EXIT_ROW - 1, startX + getListWidth() + 2, EXIT_TOP + (i + 1) * EXIT_ROW - 3, 0xAA233648);
			}
		}
		drawing.finishDrawingRectangle();
		super.render(graphicsHolder, mouseX, mouseY, delta);
		final int labelX = (width - getListWidth()) / 2 + 26;
		for (int i = 0; i < exitCheckboxes.size(); i++) {
			final int index = page * pageSize + i;
			if (index < exits.size()) {
				final String name = exits.get(index);
				final int indent = name.length() > 1 ? 16 : 0;
				final String label = getExitLabel(name);
				final List<String> lines = wrapLabel(label, getListWidth() - 30 - indent);
				for (int line = 0; line < Math.min(2, lines.size()); line++) {
					String text = lines.get(line);
					if (line == 1 && lines.size() > 2) {
						while (!text.isEmpty() && GraphicsHolder.getTextWidth(text + "…") > getListWidth() - 30 - indent) {
							text = text.substring(0, text.offsetByCodePoints(text.length(), -1));
						}
						text += "…";
					}
					graphicsHolder.drawText(TextHelper.literal(text), labelX + indent, EXIT_TOP + 3 + i * EXIT_ROW + line * 11, line == 0 ? ARGB_WHITE : 0xFFBBBBBB, false, GraphicsHolder.getDefaultLight());
				}
			}
		}
	}

	private static List<String> wrapLabel(String label, int maxWidth) {
		final List<String> lines = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (int offset = 0; offset < label.length();) {
			final int codePoint = label.codePointAt(offset);
			final String character = new String(Character.toChars(codePoint));
			if (line.length() > 0 && GraphicsHolder.getTextWidth(line + character) > maxWidth) {
				lines.add(line.toString());
				line = new StringBuilder();
			}
			line.append(character);
			offset += Character.charCount(codePoint);
		}
		if (line.length() > 0) {
			lines.add(line.toString());
		}
		return lines;
	}

	@Override
	public void onClose2() {
		MtrSignageClient.REGISTRY_CLIENT.sendPacketToServer(new PacketUpdateExitBoard(blockPos, boardWidth, boardHeight, checkboxHeader.isChecked2(), headerText.getText2(), selection.isAllExits(), new ArrayList<>(selection.getSelectedExits())));
		super.onClose2();
	}

	@Override
	public boolean isPauseScreen2() {
		return false;
	}
}
