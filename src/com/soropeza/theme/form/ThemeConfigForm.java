/******************************************************************************
 * Soropeza Theme for iDempiere                                               *
 * Copyright (C) Sergio Oropeza                                               *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation, or (at your option) any later version.    *
 *****************************************************************************/
package com.soropeza.theme.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Tab;
import org.adempiere.webui.component.Tabbox;
import org.adempiere.webui.component.Tabpanel;
import org.adempiere.webui.component.Tabpanels;
import org.adempiere.webui.component.Tabs;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.factory.ButtonFactory;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.Dialog;
import org.compiere.model.MClient;
import org.compiere.model.MColumn;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Language;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Div;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.Image;
import org.zkoss.zul.Span;
import org.zkoss.zul.Toolbarbutton;
import org.zkoss.zul.Vlayout;

import com.soropeza.theme.form.ThemeStore.ThemeScope;

/**
 * Theme Configuration: every setting of the Soropeza theme on one screen.
 *
 * Register it in AD_Form with Classname = com.soropeza.theme.form.ThemeConfigForm (the 2Pack does).
 * The fragment shares the class loader of org.adempiere.ui.zk, so the core DefaultFormFactory finds
 * the class without any OSGi service.
 *
 * Settings of the System tenant (accent color, login) are read-only from other tenants; the tenant
 * settings (labels above fields, dark mode, dashboard gadgets) apply to the tenant logged in.
 *
 * @author Sergio Oropeza
 */
public class ThemeConfigForm extends ADForm {

	/** generated serial id */
	private static final long serialVersionUID = 1690455841428970009L;
	/** Logger */
	private static final CLogger log = CLogger.getCLogger(ThemeConfigForm.class);

	private static final String[] PRESETS = {
		"#2563eb", "#0f766e", "#16a34a", "#7c3aed", "#db2777", "#dc2626", "#ea580c", "#475569"
	};

	/**
	 * Sample styles: message of the name (the hint is the same key + "Hint"), accent color, login hero color.
	 * Every accent keeps white button text at WCAG AA (4.5:1 or more).
	 */
	private static final String[][] STYLES = {
		{ "SOP_CfgStyleOcean", "#2563eb", "#1e40af" },
		{ "SOP_CfgStyleEmerald", "#047857", "#064e3b" },
		{ "SOP_CfgStyleForest", "#15803d", "#14532d" },
		{ "SOP_CfgStyleTeal", "#0e7490", "#164e63" },
		{ "SOP_CfgStyleViolet", "#6d28d9", "#4c1d95" },
		{ "SOP_CfgStyleRaspberry", "#be185d", "#831843" },
		{ "SOP_CfgStyleTerracotta", "#c2410c", "#7c2d12" },
		{ "SOP_CfgStyleGraphite", "#334155", "#0f172a" },
	};

	/** Session context */
	private Properties ctx;
	private ThemeStore store;
	private final List<Div> styleCards = new ArrayList<Div>();

	/* Appearance */
	private ColorField accentField;
	private Label accentContrast;
	private Checkbox headerColored;
	private Textbox headerName;
	private Checkbox labelAboveInput;
	private Listbox labelSize;
	private Label labelSample;

	/* Dark mode */
	private List<ThemeScope> scopes;
	private Vlayout scopeList;
	private Listbox scopeType;
	private Listbox scopeRole;
	private Listbox scopeOrg;
	private WSearchEditor scopeUser;
	private Div scopeRoleBox;
	private Div scopeUserBox;

	/* Login */
	private Checkbox modernLogin;
	private Listbox leftPanel;
	private ColorField heroColor;
	private Textbox logoUrl;
	private Listbox logoWhite;
	private Div preview;
	private Image previewLogo;
	private Label previewName;
	private Label previewTitle;

	/* Login texts */
	private Map<String, String> languages;
	private final Map<String, Map<String, Textbox>> textFields = new HashMap<String, Map<String, Textbox>>();
	private final Map<String, Checkbox> textVisible = new HashMap<String, Checkbox>();

	/* Dashboard */
	private final List<Checkbox> gadgetChecks = new ArrayList<Checkbox>();

	private Label status;

	@Override
	protected void initForm() {
		ctx = Env.getCtx();
		store = new ThemeStore(ctx);
		setSclass("sop-cfg");
		ZKUpdateUtil.setHeight(this, "100%");
		ZKUpdateUtil.setWidth(this, "100%");
		build();
	}

	/**
	 * @param AD_Message message value (SOP_Cfg*)
	 * @param args       values for the placeholders of the text
	 * @return the text in the language of the session
	 */
	private String msg(String AD_Message, Object... args) {
		return ThemeMessages.get(Env.getAD_Language(ctx), AD_Message, args);
	}

	/* ================================================================== */
	/* Layout                                                             */
	/* ================================================================== */

	private void build() {
		getChildren().clear();
		textFields.clear();
		textVisible.clear();
		gadgetChecks.clear();
		styleCards.clear();

		Div root = new Div();
		root.setSclass("sop-cfg-root");
		appendChild(root);

		Div header = new Div();
		header.setSclass("sop-cfg-header");
		Label title = new Label(msg("SOP_CfgTitle"));
		title.setSclass("sop-cfg-title");
		header.appendChild(title);
		String client = MClient.get(ctx, store.getAD_Client_ID()).getName();
		Label subtitle = new Label(msg("SOP_CfgTenant", client)
			+ (store.isSystem() ? "" : "  ·  " + msg("SOP_CfgSystemReadOnly")));
		subtitle.setSclass("sop-cfg-subtitle");
		header.appendChild(subtitle);
		if (!ThemeStore.THEME.equals(ThemeManager.getTheme()))
			header.appendChild(banner(msg("SOP_CfgOtherTheme", ThemeManager.getTheme(), ThemeStore.THEME), true));
		root.appendChild(header);

		Tabbox tabbox = new Tabbox();
		tabbox.setSclass("sop-cfg-tabbox");
		ZKUpdateUtil.setVflex(tabbox, "1");
		Tabs tabs = new Tabs();
		Tabpanels panels = new Tabpanels();
		tabbox.appendChild(tabs);
		tabbox.appendChild(panels);
		addTab(tabs, panels, msg("SOP_CfgTabAppearance"), buildAppearance());
		addTab(tabs, panels, msg("SOP_CfgDarkMode"), buildDarkMode());
		addTab(tabs, panels, msg("SOP_CfgTabLogin"), buildLogin());
		addTab(tabs, panels, msg("SOP_CfgTabLoginTexts"), buildTexts());
		addTab(tabs, panels, msg("SOP_CfgTabDashboard"), buildDashboard());
		root.appendChild(tabbox);

		Div footer = new Div();
		footer.setSclass("sop-cfg-footer");
		status = new Label();
		status.setSclass("sop-cfg-status");
		footer.appendChild(status);
		Button reload = ButtonFactory.createButton(msg("SOP_CfgReload"), null,
			msg("SOP_CfgReloadTip"));
		LayoutUtils.addSclass("sop-cfg-secondary", reload);
		reload.addEventListener(Events.ON_CLICK, e -> build());
		footer.appendChild(reload);
		Button save = ButtonFactory.createButton(msg("SOP_CfgSave"), null, null);
		LayoutUtils.addSclass("sop-cfg-save", save);
		save.addEventListener(Events.ON_CLICK, e -> save());
		footer.appendChild(save);
		root.appendChild(footer);

		refreshPreview();
		refreshStyleCards();
	}

	private void addTab(Tabs tabs, Tabpanels panels, String label, Component content) {
		Tab tab = new Tab(label);
		tabs.appendChild(tab);
		Tabpanel panel = new Tabpanel();
		panel.setSclass("sop-cfg-panel");
		panel.appendChild(content);
		panels.appendChild(panel);
	}

	private Div section(String title, String intro) {
		Div section = new Div();
		section.setSclass("sop-cfg-section");
		Label h = new Label(title);
		h.setSclass("sop-cfg-section-title");
		section.appendChild(h);
		if (intro != null) {
			Label p = new Label(intro);
			p.setSclass("sop-cfg-section-intro");
			p.setMultiline(true);
			section.appendChild(p);
		}
		return section;
	}

	/** One setting: label and help on the left, control on the right */
	private Div setting(Component parent, String label, String help, Component control) {
		Div row = new Div();
		row.setSclass("sop-cfg-row");
		Div text = new Div();
		text.setSclass("sop-cfg-row-text");
		Label l = new Label(label);
		l.setSclass("sop-cfg-label");
		text.appendChild(l);
		if (help != null) {
			Label h = new Label(help);
			h.setSclass("sop-cfg-help");
			h.setMultiline(true);
			text.appendChild(h);
		}
		row.appendChild(text);
		Div ctl = new Div();
		ctl.setSclass("sop-cfg-row-control");
		ctl.appendChild(control);
		row.appendChild(ctl);
		parent.appendChild(row);
		return row;
	}

	private Div banner(String text, boolean warning) {
		Div div = new Div();
		div.setSclass(warning ? "sop-cfg-banner sop-cfg-banner-warning" : "sop-cfg-banner");
		Label l = new Label(text);
		l.setMultiline(true);
		div.appendChild(l);
		return div;
	}

	private Div systemOnlyBanner() {
		return banner(msg("SOP_CfgSystemOnly"), false);
	}

	private Listbox select(String[][] options, String value) {
		Listbox list = new Listbox();
		list.setMold("select");
		for (String[] option : options) {
			ListItem item = list.appendItem(option[1], option[0]);
			if (option[0].equals(value))
				list.setSelectedItem(item);
		}
		if (list.getSelectedIndex() < 0 && list.getItemCount() > 0)
			list.setSelectedIndex(0);
		return list;
	}

	private static String selected(Listbox list) {
		ListItem item = list.getSelectedItem();
		return item == null || item.getValue() == null ? "" : item.getValue().toString();
	}

	/* ------------------------------------------------------------------ */
	/* Appearance                                                          */
	/* ------------------------------------------------------------------ */

	private Component buildAppearance() {
		Vlayout content = new Vlayout();
		content.setSclass("sop-cfg-content");

		Div styles = section(msg("SOP_CfgStyles"),
			msg("SOP_CfgStylesIntro"));
		Div gallery = new Div();
		gallery.setSclass("sop-cfg-styles");
		for (String[] style : STYLES)
			gallery.appendChild(styleCard(style));
		styles.appendChild(gallery);
		content.appendChild(styles);

		Div colors = section(msg("SOP_CfgAccent"),
			msg("SOP_CfgAccentIntro"));
		if (!store.isSystem())
			colors.appendChild(systemOnlyBanner());
		accentField = new ColorField(store.getSysConfig(ThemeStore.ACCENT_COLOR, 0), ThemeStore.DEFAULT_ACCENT);
		accentField.setDisabled(!store.isSystem());
		accentContrast = new Label();
		accentContrast.setSclass("sop-cfg-contrast");
		Vlayout accentBox = new Vlayout();
		accentBox.appendChild(accentField);
		accentBox.appendChild(accentContrast);
		accentField.setOnChange(() -> {
			refreshContrast();
			refreshStyleCards();
		});
		setting(colors, "SOP_THEME_ACCENT_COLOR",
			msg("SOP_CfgAccentHelp", ThemeStore.DEFAULT_ACCENT),
			accentBox);
		refreshContrast();
		content.appendChild(colors);

		Div bar = section(msg("SOP_CfgHeaderBar"), null);
		if (!store.isSystem())
			bar.appendChild(systemOnlyBanner());
		headerColored = new Checkbox();
		headerColored.setLabel(msg("SOP_CfgHeaderColored"));
		headerColored.setChecked(!"N".equals(store.getSysConfig(ThemeStore.HEADER_COLORED, 0)));
		headerColored.setDisabled(!store.isSystem());
		setting(bar, "SOP_THEME_HEADER_COLORED", msg("SOP_CfgHeaderColoredHelp"), headerColored);
		headerName = new Textbox();
		headerName.setMaxlength(40);
		String currentName = store.getSysConfig(ThemeStore.HEADER_NAME, 0);
		headerName.setValue(currentName == null ? "" : currentName);
		headerName.setDisabled(!store.isSystem());
		setting(bar, "SOP_THEME_HEADER_NAME", msg("SOP_CfgHeaderNameHelp"), headerName);
		content.appendChild(bar);

		Div windows = section(msg("SOP_CfgDataWindows"), null);
		labelAboveInput = new Checkbox();
		labelAboveInput.setLabel(msg("SOP_CfgLabelAbove"));
		labelAboveInput.setChecked("Y".equalsIgnoreCase(store.getEffectiveSysConfig(ThemeStore.LABEL_ABOVE_INPUT, "N")));
		setting(windows, "ZK_FIELD_LABEL_ABOVE_INPUT",
			msg(store.isSystem() ? "SOP_CfgLabelAboveHelpSystem" : "SOP_CfgLabelAboveHelp"),
			labelAboveInput);

		String[][] sizes = new String[ThemeStore.LABEL_FONT_SIZES.length + 1][];
		sizes[0] = new String[] { "", msg("SOP_CfgLabelSizeDefault") };
		for (int i = 0; i < ThemeStore.LABEL_FONT_SIZES.length; i++)
			sizes[i + 1] = new String[] { ThemeStore.LABEL_FONT_SIZES[i], ThemeStore.LABEL_FONT_SIZES[i] + " px" };
		String currentSize = store.getSysConfig(ThemeStore.LABEL_FONT_SIZE, 0);
		labelSize = select(sizes, currentSize == null ? "" : currentSize.trim());
		labelSize.setDisabled(!store.isSystem());
		labelSize.addEventListener(Events.ON_SELECT, e -> refreshLabelSample());
		Vlayout sizeBox = new Vlayout();
		sizeBox.appendChild(labelSize);
		Div sample = new Div();
		sample.setSclass("sop-cfg-label-sample");
		labelSample = new Label(Msg.translate(ctx, "C_BPartner_ID"));
		labelSample.setSclass("sop-cfg-label-sample-text");
		sample.appendChild(labelSample);
		Div sampleInput = new Div();
		sampleInput.setSclass("sop-cfg-label-sample-input");
		sampleInput.appendChild(new Label("Patio Fun Inc."));
		sample.appendChild(sampleInput);
		sizeBox.appendChild(sample);
		setting(windows, "SOP_THEME_LABEL_FONT_SIZE",
			msg("SOP_CfgLabelSizeHelp"),
			sizeBox);
		refreshLabelSample();
		content.appendChild(windows);

		Div header = section(msg("SOP_CfgHeaderButtons"),
			msg("SOP_CfgHeaderButtonsIntro"));
		content.appendChild(header);
		return content;
	}

	/** A clickable card with a small drawing of the login panel and a window in the style colors */
	private Div styleCard(String[] style) {
		String accent = style[1];
		String hero = style[2];
		Div card = new Div();
		card.setSclass("sop-cfg-style");
		card.setAttribute("accent", accent);
		card.setAttribute("hero", hero);
		card.setTooltiptext(msg("SOP_CfgStyleTooltip", accent, hero));

		Div mock = new Div();
		mock.setSclass("sop-cfg-style-mock");
		mock.setStyle("--sop-cfg-hero: " + hero + "; --sop-cfg-accent: " + accent + ";");
		Div heroPart = new Div();
		heroPart.setSclass("sop-cfg-style-hero");
		mock.appendChild(heroPart);
		Div window = new Div();
		window.setSclass("sop-cfg-style-window");
		Span tab = new Span();
		tab.setSclass("sop-cfg-style-tab");
		window.appendChild(tab);
		for (int i = 0; i < 2; i++) {
			Span line = new Span();
			line.setSclass("sop-cfg-style-line");
			window.appendChild(line);
		}
		Span button = new Span();
		button.setSclass("sop-cfg-style-button");
		window.appendChild(button);
		mock.appendChild(window);
		card.appendChild(mock);

		Label name = new Label(msg(style[0]));
		name.setSclass("sop-cfg-style-name");
		card.appendChild(name);
		Label hint = new Label(msg(style[0] + "Hint"));
		hint.setSclass("sop-cfg-style-hint");
		card.appendChild(hint);

		card.addEventListener(Events.ON_CLICK, e -> applyStyle(style));
		styleCards.add(card);
		return card;
	}

	private void applyStyle(String[] style) {
		if (!store.isSystem()) {
			status.setValue(msg("SOP_CfgColorsSystemOnly"));
			return;
		}
		accentField.setValue(style[1]);
		heroColor.setValue(style[2]);
		refreshContrast();
		refreshPreview();
		refreshStyleCards();
		status.setValue(msg("SOP_CfgStyleApplied", msg(style[0])));
	}

	/** Marks the card whose colors match the current fields */
	private void refreshStyleCards() {
		if (accentField == null || heroColor == null)
			return;
		String accent = accentField.getEffectiveValue();
		String hero = heroColor.getEffectiveValue();
		for (Div card : styleCards) {
			boolean current = accent.equalsIgnoreCase((String) card.getAttribute("accent"))
				&& hero.equalsIgnoreCase((String) card.getAttribute("hero"));
			card.setSclass("sop-cfg-style" + (current ? " sop-cfg-style-selected" : "")
				+ (store.isSystem() ? "" : " sop-cfg-style-disabled"));
		}
	}

	private void refreshLabelSample() {
		String size = selected(labelSize);
		labelSample.setStyle("font-size: " + (size.isEmpty() ? "12" : size) + "px;");
	}

	private void refreshContrast() {
		String color = accentField.getEffectiveValue();
		double ratio = ColorField.contrastWithWhite(color);
		String text = msg("SOP_CfgContrast", String.format("%.1f:1", ratio));
		if (ratio >= 4.5) {
			accentContrast.setValue(text + " · " + msg("SOP_CfgContrastOk"));
			accentContrast.setSclass("sop-cfg-contrast");
		} else {
			accentContrast.setValue(text + " · " + msg("SOP_CfgContrastLow"));
			accentContrast.setSclass("sop-cfg-contrast sop-cfg-contrast-low");
		}
	}

	/* ------------------------------------------------------------------ */
	/* Dark mode                                                           */
	/* ------------------------------------------------------------------ */

	private Component buildDarkMode() {
		Vlayout content = new Vlayout();
		content.setSclass("sop-cfg-content");
		scopes = store.getThemeScopes();

		Div section = section(msg("SOP_CfgScopes"),
			msg("SOP_CfgScopesIntro"));
		scopeList = new Vlayout();
		scopeList.setSclass("sop-cfg-scopes");
		section.appendChild(scopeList);
		renderScopes();

		Div add = new Div();
		add.setSclass("sop-cfg-add");
		Label addLabel = new Label(msg("SOP_CfgScopeAdd"));
		addLabel.setSclass("sop-cfg-label");
		add.appendChild(addLabel);
		scopeRoleBox = new Div();
		scopeRole = new Listbox();
		scopeRole.setMold("select");
		// role 0 (System Administrator) can't be targeted: the best match treats it as "any role"
		fillList(scopeRole, MRole.Table_Name,
			"SELECT AD_Role_ID, Name FROM AD_Role WHERE AD_Client_ID=? AND IsActive='Y' AND AD_Role_ID>0 ORDER BY Name", null);
		scopeRoleBox.appendChild(scopeRole);
		boolean hasRoles = scopeRole.getItemCount() > 0;
		scopeType = select(hasRoles
			? new String[][] { { "A", msg("SOP_CfgScopeEveryone") }, { "R", msg("SOP_CfgScopeRoleType") }, { "U", msg("SOP_CfgScopeUserType") } }
			: new String[][] { { "A", msg("SOP_CfgScopeEveryone") }, { "U", msg("SOP_CfgScopeUserType") } },
			hasRoles ? "R" : "A");
		add.appendChild(scopeType);
		add.appendChild(scopeRoleBox);

		scopeUserBox = new Div();
		try {
			int AD_Column_ID = MColumn.getColumn_ID("AD_UserDef_Theme", "AD_User_ID");
			MLookup lookup = MLookupFactory.get(ctx, getWindowNo(), 0, AD_Column_ID, DisplayType.Search);
			scopeUser = new WSearchEditor("AD_User_ID", false, false, true, lookup);
			scopeUserBox.appendChild(scopeUser.getComponent());
		} catch (Exception e) {
			log.log(Level.WARNING, "User lookup", e);
		}
		add.appendChild(scopeUserBox);

		Label orgLabel = new Label(Msg.translate(ctx, "AD_Org_ID"));
		add.appendChild(orgLabel);
		scopeOrg = new Listbox();
		scopeOrg.setMold("select");
		fillList(scopeOrg, MOrg.Table_Name,
			"SELECT AD_Org_ID, Name FROM AD_Org WHERE AD_Client_ID=? AND IsActive='Y' AND IsSummary='N' AND AD_Org_ID>0 ORDER BY Name", "*");
		add.appendChild(scopeOrg);

		Button addButton = ButtonFactory.createButton(msg("SOP_CfgScopeAddDark"), null, null);
		addButton.addEventListener(Events.ON_CLICK, e -> addScope());
		add.appendChild(addButton);
		scopeType.addEventListener(Events.ON_SELECT, e -> refreshScopeType());
		refreshScopeType();
		section.appendChild(add);
		content.appendChild(section);
		return content;
	}

	/**
	 * Fill a select list with the records of the tenant that the role can see.
	 * @param list      list to fill
	 * @param tableName table of the query, for the role access filter
	 * @param sql       SELECT of the ID and the name, with the AD_Client_ID as its only parameter
	 * @param allLabel  label of a first "0" item, or null for none
	 */
	private void fillList(Listbox list, String tableName, String sql, String allLabel) {
		if (allLabel != null)
			list.appendItem(allLabel, "0");
		sql = MRole.getDefault().addAccessSQL(sql, tableName, MRole.SQL_NOTQUALIFIED, MRole.SQL_RO);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, store.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next())
				list.appendItem(rs.getString(2), String.valueOf(rs.getInt(1)));
		} catch (Exception e) {
			log.log(Level.WARNING, sql, e);
		} finally {
			DB.close(rs, pstmt);
		}
		if (list.getItemCount() > 0)
			list.setSelectedIndex(0);
	}

	private void refreshScopeType() {
		String type = selected(scopeType);
		scopeRoleBox.setVisible("R".equals(type));
		scopeUserBox.setVisible("U".equals(type));
	}

	private String describeScope(ThemeScope s) {
		StringBuilder sb = new StringBuilder();
		if (s.AD_User_ID > 0)
			sb.append(msg("SOP_CfgScopeUser", MUser.get(ctx, s.AD_User_ID).getName()));
		if (s.AD_Role_ID > 0) {
			if (sb.length() > 0)
				sb.append(" · ");
			sb.append(msg("SOP_CfgScopeRole", MRole.get(ctx, s.AD_Role_ID).getName()));
		}
		if (sb.length() == 0)
			sb.append(msg("SOP_CfgScopeEveryone"));
		return sb.toString();
	}

	private void renderScopes() {
		scopeList.getChildren().clear();
		boolean any = false;
		for (ThemeScope s : scopes) {
			if (s.removed)
				continue;
			any = true;
			Div row = new Div();
			row.setSclass("sop-cfg-scope");
			Div who = new Div();
			who.setSclass("sop-cfg-scope-who");
			who.appendChild(new Label(describeScope(s)));
			String org = s.AD_Org_ID == 0 ? msg("SOP_CfgScopeAllOrgs")
				: MOrg.get(ctx, s.AD_Org_ID).getName();
			Label note = new Label(org
				+ (s.details > 0 ? " · " + msg("SOP_CfgScopeHasDetails") : "")
				+ (s.isOtherStylesheet() ? " · " + msg("SOP_CfgScopeOtherStylesheet", s.stylesheet) : "")
				+ (s.AD_UserDef_Theme_ID == 0 ? " · " + msg("SOP_CfgScopeNotSaved") : ""));
			note.setSclass("sop-cfg-help");
			who.appendChild(note);
			row.appendChild(who);

			Checkbox dark = new Checkbox();
			dark.setLabel(msg("SOP_CfgDarkMode"));
			dark.setChecked(s.dark);
			dark.addEventListener(Events.ON_CHECK, e -> {
				s.dark = dark.isChecked();
				s.changed = true;
			});
			row.appendChild(dark);
			if (s.isOtherStylesheet()) { // not made by this form: the row can only turn dark mode on
				scopeList.appendChild(row);
				continue;
			}

			Toolbarbutton remove = new Toolbarbutton();
			remove.setIconSclass("z-icon-trash");
			remove.setSclass("sop-cfg-remove");
			remove.setTooltiptext(s.details > 0
				? msg("SOP_CfgScopeRemoveDark")
				: msg("SOP_CfgScopeRemove"));
			remove.addEventListener(Events.ON_CLICK, e -> {
				if (s.AD_UserDef_Theme_ID == 0)
					scopes.remove(s);
				else {
					s.removed = true;
					s.changed = true;
				}
				renderScopes();
			});
			row.appendChild(remove);
			scopeList.appendChild(row);
		}
		if (!any) {
			Label empty = new Label(msg("SOP_CfgScopesEmpty"));
			empty.setSclass("sop-cfg-help");
			scopeList.appendChild(empty);
		}
	}

	private void addScope() {
		ThemeScope s = new ThemeScope();
		String type = selected(scopeType);
		if ("R".equals(type)) {
			s.AD_Role_ID = Integer.parseInt(selected(scopeRole).isEmpty() ? "0" : selected(scopeRole));
			if (s.AD_Role_ID <= 0)
				return;
		} else if ("U".equals(type)) {
			Object value = scopeUser == null ? null : scopeUser.getValue();
			if (!(value instanceof Number) || ((Number) value).intValue() <= 0) {
				Clients.showNotification(msg("SOP_CfgScopePickUser"), "warning", scopeUserBox, "end_center", 2500);
				return;
			}
			s.AD_User_ID = ((Number) value).intValue();
		}
		s.AD_Org_ID = Integer.parseInt(selected(scopeOrg).isEmpty() ? "0" : selected(scopeOrg));
		s.dark = true;
		s.changed = true;
		for (ThemeScope other : scopes) {
			if (other.sameScope(s)) {
				// already listed: bring it back and turn dark mode on
				other.removed = false;
				other.dark = true;
				other.changed = true;
				renderScopes();
				return;
			}
		}
		scopes.add(s);
		renderScopes();
	}

	/* ------------------------------------------------------------------ */
	/* Login                                                               */
	/* ------------------------------------------------------------------ */

	private Component buildLogin() {
		Vlayout content = new Vlayout();
		content.setSclass("sop-cfg-content");
		boolean ro = !store.isSystem();
		if (ro)
			content.appendChild(systemOnlyBanner());

		Div layout = new Div();
		layout.setSclass("sop-cfg-login");
		Vlayout settings = new Vlayout();
		settings.setSclass("sop-cfg-login-settings");

		Div screen = section(msg("SOP_CfgScreen"), null);
		modernLogin = new Checkbox();
		modernLogin.setLabel(msg("SOP_CfgModernLogin"));
		modernLogin.setChecked(store.isModernLogin());
		modernLogin.setDisabled(ro);
		setting(screen, msg("SOP_CfgBrandPanel"),
			msg("SOP_CfgModernLoginHelp"),
			modernLogin);
		leftPanel = select(new String[][] {
			{ "Y", msg("SOP_CfgVisible") }, { "H", msg("SOP_CfgCollapsed") }, { "I", msg("SOP_CfgHidden") } },
			store.getEffectiveSysConfig(ThemeStore.LOGIN_LEFT_PANEL, "Y"));
		leftPanel.setDisabled(ro);
		setting(screen, "APPLICATION_LOGIN_LEFT_PANEL_SHOWN",
			msg("SOP_CfgLeftPanelHelp"),
			leftPanel);
		settings.appendChild(screen);

		Div brand = section(msg("SOP_CfgBrand"), null);
		heroColor = new ColorField(store.getSysConfig(ThemeStore.HERO_COLOR, 0), ThemeStore.DEFAULT_HERO_COLOR);
		heroColor.setDisabled(ro);
		heroColor.setOnChange(() -> {
			refreshPreview();
			refreshStyleCards();
		});
		setting(brand, "SOP_LOGIN_HERO_COLOR",
			msg("SOP_CfgHeroColorHelp"),
			heroColor);
		String logoLarge = store.getSysConfig(ThemeStore.LOGO_LARGE, 0);
		String heroLogoWhite = store.getSysConfig(ThemeStore.HERO_LOGO_WHITE, 0);
		logoUrl = new Textbox(Util.isEmpty(logoLarge) ? "" : logoLarge);
		logoUrl.setPlaceholder(msg("SOP_CfgLogoPlaceholder"));
		ZKUpdateUtil.setHflex(logoUrl, "1");
		logoUrl.setDisabled(ro);
		logoUrl.addEventListener(Events.ON_CHANGE, e -> refreshPreview());
		setting(brand, "ZK_LOGO_LARGE",
			msg("SOP_CfgLogoHelp"),
			logoUrl);
		logoWhite = select(new String[][] {
			{ "", msg("SOP_CfgLogoWhiteAuto") },
			{ "Y", msg("SOP_CfgLogoWhiteYes") },
			{ "N", msg("SOP_CfgLogoWhiteNo") } },
			heroLogoWhite == null ? "" : heroLogoWhite.toUpperCase());
		logoWhite.setDisabled(ro);
		logoWhite.addEventListener(Events.ON_SELECT, e -> refreshPreview());
		setting(brand, "SOP_LOGIN_HERO_LOGO_WHITE",
			msg("SOP_CfgLogoWhiteHelp"),
			logoWhite);
		settings.appendChild(brand);
		layout.appendChild(settings);

		Vlayout previewBox = new Vlayout();
		previewBox.setSclass("sop-cfg-preview-box");
		Label previewLabel = new Label(msg("SOP_CfgPreview"));
		previewLabel.setSclass("sop-cfg-label");
		previewBox.appendChild(previewLabel);
		preview = new Div();
		preview.setSclass("sop-cfg-preview");
		Div brandRow = new Div();
		brandRow.setSclass("sop-cfg-preview-brand");
		previewLogo = new Image();
		brandRow.appendChild(previewLogo);
		previewName = new Label();
		previewName.setSclass("sop-cfg-preview-name");
		brandRow.appendChild(previewName);
		preview.appendChild(brandRow);
		previewTitle = new Label();
		previewTitle.setSclass("sop-cfg-preview-title");
		preview.appendChild(previewTitle);
		Div fakeCards = new Div();
		fakeCards.setSclass("sop-cfg-preview-cards");
		for (int i = 0; i < 3; i++) {
			Span card = new Span();
			card.setSclass("sop-cfg-preview-card");
			fakeCards.appendChild(card);
		}
		preview.appendChild(fakeCards);
		previewBox.appendChild(preview);
		Label previewHelp = new Label(msg("SOP_CfgPreviewHelp"));
		previewHelp.setSclass("sop-cfg-help");
		previewHelp.setMultiline(true);
		previewBox.appendChild(previewHelp);
		layout.appendChild(previewBox);

		content.appendChild(layout);
		return content;
	}

	private void refreshPreview() {
		if (preview == null || heroColor == null)
			return;
		String color = heroColor.getEffectiveValue();
		preview.setStyle("--sop-cfg-hero: " + color + ";");

		String logo = logoUrl.getValue() == null ? "" : logoUrl.getValue().trim();
		boolean stock = logo.isEmpty();
		if (stock)
			logo = ThemeManager.getThemeResource("images/login-logo.png");
		String white = selected(logoWhite);
		boolean paintWhite = white.isEmpty() ? stock : "Y".equals(white);
		previewLogo.setSrc(logo);
		previewLogo.setSclass("sop-cfg-preview-logo" + (paintWhite ? " sop-cfg-preview-logo-white" : " sop-cfg-preview-logo-boxed"));

		String language = Env.getAD_Language(ctx);
		previewName.setValue(previewText("SOP_LoginHeroName", language));
		previewTitle.setValue(previewText("SOP_LoginHeroTitle", language));
	}

	private String previewText(String key, String language) {
		String[] def = heroText(key);
		Map<String, Textbox> fields = textFields.get(key);
		Checkbox visible = textVisible.get(key);
		if (visible != null && !visible.isChecked())
			return "";
		if (fields != null) {
			Textbox box = fields.get(language);
			if (box == null)
				box = fields.get(Language.getBaseAD_Language());
			if (box != null) {
				String value = box.getValue() == null ? "" : box.getValue().trim();
				if (ThemeStore.HIDDEN.equals(value))
					return "";
				if (!value.isEmpty())
					return value;
			}
		}
		return ThemeStore.defaultText(def, language);
	}

	private static String[] heroText(String key) {
		for (String[] h : ThemeStore.HERO_TEXTS)
			if (h[0].equals(key))
				return h;
		return null;
	}

	/* ------------------------------------------------------------------ */
	/* Login texts                                                         */
	/* ------------------------------------------------------------------ */

	private String textLabel(String key) {
		switch (key) {
		case "SOP_LoginHeroName": return msg("SOP_CfgTextName");
		case "SOP_LoginHeroSubtitle": return msg("SOP_CfgTextSubtitle");
		case "SOP_LoginHeroBadge": return msg("SOP_CfgTextBadge");
		case "SOP_LoginHeroTitle": return msg("SOP_CfgTextTitle");
		case "SOP_LoginHeroText": return msg("SOP_CfgTextText");
		case "SOP_LoginHeroCard1Title": return msg("SOP_CfgTextCard1Title");
		case "SOP_LoginHeroCard1Text": return msg("SOP_CfgTextCard1Text");
		case "SOP_LoginHeroCard2Title": return msg("SOP_CfgTextCard2Title");
		case "SOP_LoginHeroCard2Text": return msg("SOP_CfgTextCard2Text");
		case "SOP_LoginHeroCard3Title": return msg("SOP_CfgTextCard3Title");
		case "SOP_LoginHeroCard3Text": return msg("SOP_CfgTextCard3Text");
		default: return key;
		}
	}

	private Component buildTexts() {
		Vlayout content = new Vlayout();
		content.setSclass("sop-cfg-content");
		boolean ro = !store.isSystem();
		if (ro)
			content.appendChild(systemOnlyBanner());

		Div section = section(msg("SOP_CfgTexts"),
			msg("SOP_CfgTextsIntro"));

		languages = store.getLanguages();
		Map<String, Map<String, String>> stored = store.getHeroTexts(languages);

		Div grid = new Div();
		grid.setSclass("sop-cfg-texts");
		grid.setStyle("--sop-cfg-text-cols: " + languages.size() + ";");
		Div head = new Div();
		head.setSclass("sop-cfg-texts-row sop-cfg-texts-head");
		head.appendChild(new Label(msg("SOP_CfgTextsElement")));
		for (String name : languages.values())
			head.appendChild(new Label(name));
		head.appendChild(new Label(msg("SOP_CfgVisible")));
		grid.appendChild(head);

		for (String[] h : ThemeStore.HERO_TEXTS) {
			String key = h[0];
			Map<String, String> values = stored.get(key);
			boolean hidden = values != null && ThemeStore.HIDDEN.equals(values.get(Language.getBaseAD_Language()));
			Div row = new Div();
			row.setSclass("sop-cfg-texts-row");
			Div name = new Div();
			Label l = new Label(textLabel(key));
			l.setSclass("sop-cfg-label");
			name.appendChild(l);
			Label k = new Label(key);
			k.setSclass("sop-cfg-help sop-cfg-key");
			name.appendChild(k);
			row.appendChild(name);

			Map<String, Textbox> fields = new HashMap<String, Textbox>();
			for (String language : languages.keySet()) {
				String def = ThemeStore.defaultText(h, language);
				String value = values == null ? "" : values.get(language);
				if (value == null || value.equals(def) || hidden)
					value = "";
				Textbox box = new Textbox(value);
				box.setPlaceholder(def);
				ZKUpdateUtil.setHflex(box, "1");
				if (key.endsWith("Text")) {
					box.setMultiline(true);
					box.setRows(2);
				}
				box.setDisabled(ro || hidden);
				box.addEventListener(Events.ON_CHANGE, e -> refreshPreview());
				fields.put(language, box);
				row.appendChild(box);
			}
			textFields.put(key, fields);

			Checkbox visible = new Checkbox();
			visible.setChecked(!hidden);
			visible.setDisabled(ro);
			visible.addEventListener(Events.ON_CHECK, e -> {
				for (Textbox box : fields.values())
					box.setDisabled(!visible.isChecked());
				refreshPreview();
			});
			textVisible.put(key, visible);
			row.appendChild(visible);
			grid.appendChild(row);
		}
		section.appendChild(grid);

		if (!ro) {
			Button defaults = ButtonFactory.createButton(msg("SOP_CfgTextsDefaults"), null, null);
			defaults.addEventListener(Events.ON_CLICK, e -> {
				for (String key : textFields.keySet()) {
					textVisible.get(key).setChecked(true);
					for (Textbox box : textFields.get(key).values()) {
						box.setValue("");
						box.setDisabled(false);
					}
				}
				refreshPreview();
			});
			section.appendChild(defaults);
		}
		content.appendChild(section);
		return content;
	}

	/* ------------------------------------------------------------------ */
	/* Dashboard                                                           */
	/* ------------------------------------------------------------------ */

	private Component buildDashboard() {
		Vlayout content = new Vlayout();
		content.setSclass("sop-cfg-content");
		Div section = section(msg("SOP_CfgGadgets"),
			msg("SOP_CfgGadgetsIntro"));
		String[][] descriptions = {
			{ msg("SOP_CfgGadgetKpiHelp") },
			{ msg("SOP_CfgGadgetPendingHelp") },
			{ msg("SOP_CfgGadgetPerformanceHelp") },
		};
		for (int i = 0; i < ThemeStore.GADGETS.length; i++) {
			Object[] g = ThemeStore.GADGETS[i];
			int state = store.getGadgetState((String) g[0]);
			Checkbox check = new Checkbox();
			check.setLabel(Msg.translate(ctx, "IsActive"));
			check.setChecked(state > 0);
			if (state == 2) {
				check.setDisabled(true);
				check.setTooltiptext(msg("SOP_CfgGadgetInSystemTip"));
			}
			gadgetChecks.add(check);
			setting(section, ThemeStore.gadgetName(g, Env.getAD_Language(ctx)),
				descriptions[i][0] + "  (" + g[0] + ")" + (state == 2 ? "  ·  " + msg("SOP_CfgGadgetInSystem") : ""),
				check);
		}
		content.appendChild(section);
		return content;
	}

	/* ================================================================== */
	/* Save                                                               */
	/* ================================================================== */

	private void save() {
		boolean system = store.isSystem();
		if (system) {
			if (!accentField.isValid() || !heroColor.isValid()) {
				Dialog.error(getWindowNo(), "Error", msg("SOP_CfgInvalidColor"));
				return;
			}
			if (!ThemeStore.HEADER_NAME_PATTERN.matcher(headerName.getValue().trim()).matches()) {
				Dialog.error(getWindowNo(), "Error", msg("SOP_CfgInvalidHeaderName"));
				return;
			}
		}

		Trx trx = Trx.get(Trx.createTrxName("SOPTheme"), true);
		String trxName = trx.getTrxName();
		try {
			if (system) {
				store.setSysConfig(ThemeStore.ACCENT_COLOR, accentField.getValue(),
					"Soropeza Theme: accent color (hex #RGB or #RRGGBB, empty = default blue)", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setSysConfig(ThemeStore.HEADER_COLORED, headerColored.isChecked() ? "Y" : "N",
					"Soropeza Theme: N keeps the desktop header white; otherwise it is painted with the accent color", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setSysConfig(ThemeStore.HEADER_NAME, headerName.getValue(),
					"Soropeza Theme: name shown beside the header logo", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setSysConfig(ThemeStore.LABEL_FONT_SIZE, selected(labelSize),
					"Soropeza Theme: font size in px of the field labels (11-16, empty = theme default)", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setSysConfig(ThemeStore.HERO_COLOR, heroColor.getValue(),
					"Soropeza Theme: base color of the login brand panel (hex #RGB or #RRGGBB)", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setSysConfig(ThemeStore.HERO_LOGO_WHITE, selected(logoWhite),
					"Soropeza Theme: Y/N paint the login brand panel logo white", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setSysConfig(ThemeStore.LOGO_LARGE, logoUrl.getValue(),
					"Large logo (login)", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				if (!selected(leftPanel).equals(store.getEffectiveSysConfig(ThemeStore.LOGIN_LEFT_PANEL, "Y")))
					store.setSysConfig(ThemeStore.LOGIN_LEFT_PANEL, selected(leftPanel),
						"Login left panel: Y shown, H collapsed, I hidden", MSysConfig.CONFIGURATIONLEVEL_System, trxName);
				store.setModernLogin(modernLogin.isChecked(), msg("SOP_CfgModernLoginName"), trxName);

				String base = Language.getBaseAD_Language();
				for (String[] h : ThemeStore.HERO_TEXTS) {
					boolean visible = textVisible.get(h[0]).isChecked();
					Map<String, String> byLanguage = new HashMap<String, String>();
					for (Map.Entry<String, Textbox> e : textFields.get(h[0]).entrySet()) {
						String value = e.getValue().getValue() == null ? "" : e.getValue().getValue().trim();
						if (!visible)
							value = ThemeStore.HIDDEN;
						else if (value.isEmpty())
							value = ThemeStore.defaultText(h, e.getKey());
						byLanguage.put(e.getKey(), value);
					}
					if (!byLanguage.containsKey(base))
						byLanguage.put(base, ThemeStore.defaultText(h, base));
					store.setHeroText(h, byLanguage, trxName);
				}
			}

			// only when changed, so saving does not pin a tenant value over the System default
			String labelAbove = labelAboveInput.isChecked() ? "Y" : "N";
			if (!labelAbove.equalsIgnoreCase(store.getEffectiveSysConfig(ThemeStore.LABEL_ABOVE_INPUT, "N")))
				store.setSysConfig(ThemeStore.LABEL_ABOVE_INPUT, labelAbove,
					"Y/N - Define that label of AD window field is positioned above the input field instead of to the left.",
					MSysConfig.CONFIGURATIONLEVEL_Client, trxName);

			for (ThemeScope s : scopes)
				if (s.changed)
					store.saveThemeScope(s, msg("SOP_CfgDarkMode"), trxName);

			for (int i = 0; i < ThemeStore.GADGETS.length; i++) {
				Checkbox check = gadgetChecks.get(i);
				if (check.isDisabled())
					continue;
				Object[] g = ThemeStore.GADGETS[i];
				store.setGadget(g, check.isChecked(), trxName);
			}

			trx.commit(true);
		} catch (Exception e) {
			trx.rollback();
			log.log(Level.SEVERE, "Save theme configuration", e);
			Dialog.error(getWindowNo(), "SaveError", e.getLocalizedMessage());
			return;
		} finally {
			trx.close();
		}
		ThemeStore.resetCaches();
		build();
		status.setValue(msg("SOP_CfgSaved"));
		Clients.showNotification(msg("SOP_CfgSavedNotification"), "info", status, "top_right", 2500);
	}

	/* ================================================================== */
	/* Color field                                                         */
	/* ================================================================== */

	/** Hex text box with a swatch, preset colors and a reset button */
	static class ColorField extends Hlayout {
		/** generated serial id */
		private static final long serialVersionUID = -5135024944419099147L;
		private final Textbox text = new Textbox();
		private final Div swatch = new Div();
		private final String defaultValue;
		private final Div presets = new Div();
		private final Toolbarbutton reset = new Toolbarbutton();
		private Runnable onChange;

		/**
		 * @param value        stored value, null or empty for the default
		 * @param defaultValue color used while the field is empty
		 */
		ColorField(String value, String defaultValue) {
			this.defaultValue = defaultValue;
			setSclass("sop-cfg-color");
			setValign("middle");
			swatch.setSclass("sop-cfg-swatch");
			appendChild(swatch);
			text.setValue(value == null ? "" : value);
			text.setPlaceholder(defaultValue);
			text.setMaxlength(7);
			text.setCols(9);
			text.addEventListener(Events.ON_CHANGE, e -> changed());
			appendChild(text);
			presets.setSclass("sop-cfg-presets");
			for (String color : PRESETS) {
				Span p = new Span();
				p.setSclass("sop-cfg-preset");
				p.setStyle("background:" + color);
				p.setTooltiptext(color);
				p.addEventListener(Events.ON_CLICK, e -> {
					if (text.isDisabled())
						return;
					text.setValue(color);
					changed();
				});
				presets.appendChild(p);
			}
			appendChild(presets);
			reset.setIconSclass("z-icon-undo");
			reset.setTooltiptext("Default " + defaultValue);
			reset.addEventListener(Events.ON_CLICK, e -> {
				text.setValue("");
				changed();
			});
			appendChild(reset);
			paint();
		}

		void setOnChange(Runnable onChange) {
			this.onChange = onChange;
		}

		void setDisabled(boolean disabled) {
			text.setDisabled(disabled);
			reset.setDisabled(disabled);
			presets.setSclass(disabled ? "sop-cfg-presets sop-cfg-presets-disabled" : "sop-cfg-presets");
		}

		/** Sets the value without firing the change callback */
		void setValue(String value) {
			text.setValue(value == null ? "" : value);
			paint();
		}

		/** @return the typed value, "" for the default */
		String getValue() {
			return text.getValue() == null ? "" : text.getValue().trim();
		}

		boolean isValid() {
			return getValue().isEmpty() || ThemeStore.isHexColor(getValue());
		}

		String getEffectiveValue() {
			return isValid() && !getValue().isEmpty() ? getValue() : defaultValue;
		}

		private void changed() {
			paint();
			if (onChange != null)
				onChange.run();
		}

		private void paint() {
			swatch.setStyle("background:" + getEffectiveValue());
			text.setSclass(isValid() ? "sop-cfg-hex" : "sop-cfg-hex sop-cfg-invalid");
		}

		/** WCAG contrast ratio of a hex color against white */
		static double contrastWithWhite(String hex) {
			if (!ThemeStore.isHexColor(hex))
				return 21;
			String h = hex.trim().substring(1);
			if (h.length() == 3)
				h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
			double r = channel(Integer.parseInt(h.substring(0, 2), 16));
			double g = channel(Integer.parseInt(h.substring(2, 4), 16));
			double b = channel(Integer.parseInt(h.substring(4, 6), 16));
			double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
			return 1.05 / (luminance + 0.05);
		}

		private static double channel(int c) {
			double s = c / 255.0;
			return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
		}
	}
}
