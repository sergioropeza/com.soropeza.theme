/******************************************************************************
 * Soropeza Theme for iDempiere                                               *
 * Copyright (C) Sergio Oropeza                                               *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation, or (at your option) any later version.    *
 *****************************************************************************/
package com.soropeza.theme.form;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

import org.compiere.util.Language;
import org.compiere.util.Msg;

/**
 * Texts of the Theme Configuration form.
 * <p>
 * Each text is an AD_Message (SOP_Cfg*, shipped in the 2Pack) and is read with {@link Msg}, so it can be
 * translated from the Message window like any other message. The Spanish and English texts below are the
 * fallback: they are used when the message is missing (2Pack not imported) or has no translation for the
 * session language (Pack In skips translations unless TWOPACK_HANDLE_TRANSLATIONS=Y), so a Spanish session
 * never falls back to the English base text.
 *
 * @author Sergio Oropeza
 */
public final class ThemeMessages {

	/** AD_Message value, Spanish text, English text */
	static final String[][] MESSAGES = {
		{ "SOP_CfgTitle", "Configuración del tema", "Theme Configuration" },
		{ "SOP_CfgTenant", "Empresa: {0}", "Tenant: {0}" },
		{ "SOP_CfgSystemReadOnly", "Lo que es de System se muestra en solo lectura", "System settings are shown read-only" },
		{ "SOP_CfgOtherTheme", "El tema activo es \"{0}\". Este plugin estiliza \"{1}\": cambiar el SysConfig ZK_THEME para verlo.", "The active theme is \"{0}\". This plugin styles \"{1}\": set SysConfig ZK_THEME to see it." },
		{ "SOP_CfgTabAppearance", "Apariencia", "Appearance" },
		{ "SOP_CfgDarkMode", "Modo oscuro", "Dark mode" },
		{ "SOP_CfgTabLogin", "Login", "Login" },
		{ "SOP_CfgTabLoginTexts", "Textos del login", "Login texts" },
		{ "SOP_CfgTabDashboard", "Dashboard", "Dashboard" },
		{ "SOP_CfgReload", "Recargar", "Reload" },
		{ "SOP_CfgReloadTip", "Descartar los cambios sin guardar", "Discard unsaved changes" },
		{ "SOP_CfgSave", "Guardar", "Save" },
		{ "SOP_CfgSystemOnly", "Estos valores son del client System y valen para todas las empresas. Para cambiarlos, abrir esta forma con un rol del client System.", "These values belong to the System tenant and apply to every tenant. To change them, open this form with a System tenant role." },
		{ "SOP_CfgStyleOcean", "Océano", "Ocean" },
		{ "SOP_CfgStyleOceanHint", "El azul de siempre: sobrio y neutro.", "The classic blue: sober and neutral." },
		{ "SOP_CfgStyleEmerald", "Esmeralda", "Emerald" },
		{ "SOP_CfgStyleEmeraldHint", "Fresco: salud, servicios, agro.", "Fresh: health, services, agriculture." },
		{ "SOP_CfgStyleForest", "Bosque", "Forest" },
		{ "SOP_CfgStyleForestHint", "Natural: alimentos, campo, sostenibilidad.", "Natural: food, farming, sustainability." },
		{ "SOP_CfgStyleTeal", "Petróleo", "Teal" },
		{ "SOP_CfgStyleTealHint", "Técnico: logística, industria, energía.", "Technical: logistics, industry, energy." },
		{ "SOP_CfgStyleViolet", "Violeta", "Violet" },
		{ "SOP_CfgStyleVioletHint", "Moderno: tecnología, educación, diseño.", "Modern: technology, education, design." },
		{ "SOP_CfgStyleRaspberry", "Frambuesa", "Raspberry" },
		{ "SOP_CfgStyleRaspberryHint", "Cálido: moda, retail, cosmética.", "Warm: fashion, retail, cosmetics." },
		{ "SOP_CfgStyleTerracotta", "Terracota", "Terracotta" },
		{ "SOP_CfgStyleTerracottaHint", "Enérgico: construcción, restaurantes.", "Energetic: construction, restaurants." },
		{ "SOP_CfgStyleGraphite", "Grafito", "Graphite" },
		{ "SOP_CfgStyleGraphiteHint", "Corporativo: finanzas, legal, consultoría.", "Corporate: finance, legal, consulting." },
		{ "SOP_CfgStylesIntro", "Combinaciones listas de color de acento y color del login. Un clic llena los dos campos (este y el de la pestaña Login); nada cambia hasta pulsar Guardar.", "Ready-made pairs of accent color and login color. One click fills both fields (this one and the one in the Login tab); nothing changes until you press Save." },
		{ "SOP_CfgStyles", "Estilos de ejemplo", "Sample styles" },
		{ "SOP_CfgAccent", "Color de acento", "Accent color" },
		{ "SOP_CfgAccentIntro", "El color de botones, enlaces, pestañas activas, foco y selección, en claro y en oscuro. Los tonos de hover, fondo suave y selección se calculan a partir de él.", "The color of buttons, links, active tabs, focus and selection, in light and dark mode. Hover, soft background and selection shades are derived from it." },
		{ "SOP_CfgAccentHelp", "Vacío = azul por defecto ({0}). Se ve al recargar el navegador (Ctrl+Shift+R).", "Empty = default blue ({0}). Shows after a browser reload (Ctrl+Shift+R)." },
		{ "SOP_CfgDataWindows", "Ventanas de datos", "Data windows" },
		{ "SOP_CfgLabelAbove", "Etiquetas arriba de cada campo", "Labels above each field" },
		{ "SOP_CfgLabelAboveHelpSystem", "Opción nativa de iDempiere para la que está pensado el tema: campos de 32px, grupos como tarjetas y más aire entre filas. Aplica a esta empresa (en System: valor por defecto de todas), al abrir una ventana nueva.", "Native iDempiere option the theme is designed for: 32px fields, field groups as cards and more room between rows. Applies to this tenant (from System: default for all), on the next window opened." },
		{ "SOP_CfgLabelAboveHelp", "Opción nativa de iDempiere para la que está pensado el tema: campos de 32px, grupos como tarjetas y más aire entre filas. Aplica a esta empresa, al abrir una ventana nueva.", "Native iDempiere option the theme is designed for: 32px fields, field groups as cards and more room between rows. Applies to this tenant, on the next window opened." },
		{ "SOP_CfgLabelSizeDefault", "Por defecto (12px arriba del campo, 13px al lado)", "Default (12px above the field, 13px beside it)" },
		{ "SOP_CfgLabelSizeHelp", "Tamaño del texto de las etiquetas de todos los campos, en las ventanas de datos. Es del client System (vale para todas las empresas) y se ve al recargar el navegador (Ctrl+Shift+R).", "Font size of every field label in data windows. Belongs to the System tenant (applies to every tenant) and shows after a browser reload (Ctrl+Shift+R)." },
		{ "SOP_CfgHeaderButtons", "Botones del encabezado", "Header buttons" },
		{ "SOP_CfgHeaderButtonsIntro", "Cada usuario puede cambiar entre claro, oscuro y automático, y entre densidad normal y compacta, con los dos botones junto a su nombre. Esa elección se guarda en su navegador y tiene prioridad sobre el modo oscuro configurado aquí.", "Each user can switch between light, dark and automatic, and between normal and compact density, with the two buttons next to their name. The choice is kept in their browser and wins over the dark mode configured here." },
		{ "SOP_CfgStyleTooltip", "Acento {0} · Login {1}", "Accent {0} · Login {1}" },
		{ "SOP_CfgColorsSystemOnly", "Los colores son del client System: abrir esta forma con un rol de System para cambiarlos.", "Colors belong to the System tenant: open this form with a System role to change them." },
		{ "SOP_CfgStyleApplied", "Estilo \"{0}\" aplicado. Pulsar Guardar y recargar el navegador (Ctrl+Shift+R) para verlo.", "Style \"{0}\" applied. Press Save and reload the browser (Ctrl+Shift+R) to see it." },
		{ "SOP_CfgContrast", "Contraste con texto blanco: {0}", "Contrast with white text: {0}" },
		{ "SOP_CfgContrastOk", "cumple WCAG AA", "meets WCAG AA" },
		{ "SOP_CfgContrastLow", "bajo: el texto de los botones va a costar leerse (mínimo 4.5:1)", "low: button text will be hard to read (minimum 4.5:1)" },
		{ "SOP_CfgHeaderBar", "Encabezado", "Header" },
		{ "SOP_CfgHeaderColored", "Encabezado con el color de acento", "Header in the accent color" },
		{ "SOP_CfgHeaderColoredHelp", "Pinta la barra superior con un degradado del color de acento y texto blanco (activo por defecto; si el acento es muy claro se oscurece solo). Es del client System y se ve al recargar el navegador (Ctrl+Shift+R).", "Paints the top bar with a gradient of the accent color and white text (on by default; a very light accent is darkened automatically). Belongs to the System tenant and shows after a browser reload (Ctrl+Shift+R)." },
		{ "SOP_CfgHeaderNameHelp", "Nombre junto al logo, hasta 40 caracteres. Vacío = solo el logo.", "Name beside the logo, up to 40 characters. Empty = logo only." },
		{ "SOP_CfgInvalidHeaderName", "El nombre del encabezado solo admite letras sin acentos, números, espacios y . & _ ( ) -", "The header name only allows unaccented letters, digits, spaces and . & _ ( ) -" },
		{ "SOP_CfgScopes", "A quién se le aplica", "Who gets it" },
		{ "SOP_CfgScopesIntro", "Cada fila es un registro de Theme Customization de esta empresa. Si a un usuario le corresponden varias filas, se aplica solo la más específica (usuario, después rol, después organización): una fila sin modo oscuro para un rol le quita el modo oscuro de \"Todos\" a ese rol. Los cambios se ven al volver a iniciar sesión.", "Each row is a Theme Customization record of this tenant. When several rows match a user only the most specific one applies (user, then role, then organization): a row without dark mode for a role takes the \"Everyone\" dark mode away from that role. Changes show on the next login." },
		{ "SOP_CfgScopeAdd", "Agregar:", "Add:" },
		{ "SOP_CfgScopeEveryone", "Todos", "Everyone" },
		{ "SOP_CfgScopeRoleType", "Un rol", "A role" },
		{ "SOP_CfgScopeUserType", "Un usuario", "A user" },
		{ "SOP_CfgScopeAddDark", "Agregar con modo oscuro", "Add with dark mode" },
		{ "SOP_CfgScopeUser", "Usuario: {0}", "User: {0}" },
		{ "SOP_CfgScopeRole", "Rol: {0}", "Role: {0}" },
		{ "SOP_CfgScopeAllOrgs", "todas las organizaciones", "every organization" },
		{ "SOP_CfgScopeHasDetails", "también tiene otras personalizaciones (p. ej. el login)", "also has other customizations (e.g. the login)" },
		{ "SOP_CfgScopeOtherStylesheet", "usa otra hoja de estilo: {0}", "uses another stylesheet: {0}" },
		{ "SOP_CfgScopeNotSaved", "nueva, sin guardar", "new, not saved" },
		{ "SOP_CfgScopeRemoveDark", "Quitar el modo oscuro (el registro se conserva por sus otras personalizaciones)", "Remove dark mode (the record is kept for its other customizations)" },
		{ "SOP_CfgScopeRemove", "Quitar la fila", "Remove the row" },
		{ "SOP_CfgScopesEmpty", "Nadie tiene modo oscuro configurado: todos ven el tema claro (salvo que lo cambien con el botón del encabezado).", "Nobody has dark mode configured: everyone gets the light theme (unless they switch with the header button)." },
		{ "SOP_CfgScopePickUser", "Elegir un usuario", "Pick a user" },
		{ "SOP_CfgScreen", "Pantalla", "Screen" },
		{ "SOP_CfgModernLogin", "Login en pantalla dividida", "Split-screen login" },
		{ "SOP_CfgBrandPanel", "Panel de marca", "Brand panel" },
		{ "SOP_CfgModernLoginHelp", "Suma el panel de marca a la izquierda de la tarjeta de login (crea el registro de Theme Customization del client System). Se oculta en pantallas de menos de 1024px.", "Adds the brand panel left of the login card (creates the System tenant Theme Customization record). Hidden on screens narrower than 1024px." },
		{ "SOP_CfgVisible", "Visible", "Visible" },
		{ "SOP_CfgCollapsed", "Colapsado", "Collapsed" },
		{ "SOP_CfgHidden", "Oculto", "Hidden" },
		{ "SOP_CfgLeftPanelHelp", "Opción estándar de iDempiere para el panel izquierdo del login.", "Standard iDempiere option for the left login panel." },
		{ "SOP_CfgBrand", "Marca", "Brand" },
		{ "SOP_CfgHeroColorHelp", "Color base del panel. El botón de la tarjeta de login usa el mismo color.", "Base color of the panel. The login card button uses the same color." },
		{ "SOP_CfgLogoPlaceholder", "Logo de iDempiere", "iDempiere logo" },
		{ "SOP_CfgLogoHelp", "Estándar de iDempiere: URL (https://...) o ruta del tema (~./...). Vacío = logo de iDempiere.", "Standard iDempiere: URL (https://...) or theme path (~./...). Empty = iDempiere logo." },
		{ "SOP_CfgLogoWhiteAuto", "Automático (blanco solo con el logo de iDempiere)", "Automatic (white only with the iDempiere logo)" },
		{ "SOP_CfgLogoWhiteYes", "Sí: pintarlo de blanco", "Yes: paint it white" },
		{ "SOP_CfgLogoWhiteNo", "No: en sus colores, sobre un recuadro blanco", "No: in its own colors, on a white box" },
		{ "SOP_CfgLogoWhiteHelp", "Usar \"Sí\" solo con PNG/SVG de fondo transparente: un fondo opaco queda como un cuadrado blanco.", "Use \"Yes\" only with a transparent PNG/SVG: an opaque background turns into a white square." },
		{ "SOP_CfgPreview", "Vista previa", "Preview" },
		{ "SOP_CfgPreviewHelp", "Aproximada: el login real se ve en una ventana privada (incógnito) del navegador, sin cerrar esta sesión.", "Approximate: open the real login in a private (incognito) browser window, without closing this session." },
		{ "SOP_CfgTextName", "Nombre junto al logo", "Name next to the logo" },
		{ "SOP_CfgTextSubtitle", "Línea debajo del nombre", "Line under the name" },
		{ "SOP_CfgTextBadge", "Etiqueta chica", "Small badge" },
		{ "SOP_CfgTextTitle", "Titular", "Headline" },
		{ "SOP_CfgTextText", "Bajada", "Lead text" },
		{ "SOP_CfgTextCard1Title", "Tarjeta 1: título", "Card 1: title" },
		{ "SOP_CfgTextCard1Text", "Tarjeta 1: texto", "Card 1: text" },
		{ "SOP_CfgTextCard2Title", "Tarjeta 2: título", "Card 2: title" },
		{ "SOP_CfgTextCard2Text", "Tarjeta 2: texto", "Card 2: text" },
		{ "SOP_CfgTextCard3Title", "Tarjeta 3: título", "Card 3: title" },
		{ "SOP_CfgTextCard3Text", "Tarjeta 3: texto", "Card 3: text" },
		{ "SOP_CfgTexts", "Panel de marca del login", "Login brand panel" },
		{ "SOP_CfgTextsIntro", "Un texto por idioma del sistema; el panel usa el idioma elegido en el login y cambia con él. Vacío = texto por defecto. Desmarcar \"Visible\" oculta el elemento (se guarda como \"-\"). Una tarjeta sin título ni texto no se muestra. Los cambios se ven al recargar el login, sin Reinicia Cache.", "One text per system language; the panel uses the language picked on the login and follows it. Empty = default text. Unticking \"Visible\" hides the element (stored as \"-\"). A card with no title and no text is not shown. Changes show when the login page is reloaded, no cache reset needed." },
		{ "SOP_CfgTextsElement", "Elemento", "Element" },
		{ "SOP_CfgTextsDefaults", "Volver a los textos por defecto", "Back to the default texts" },
		{ "SOP_CfgGadgets", "Gadgets del plugin", "Plugin gadgets" },
		{ "SOP_CfgGadgetsIntro", "Dados de alta en Dashboard Content para todos los usuarios de esta empresa. Cada usuario los puede mover o cerrar desde su dashboard. Aparecen al volver a iniciar sesión.", "Registered in Dashboard Content for every user of this tenant. Each user can move or close them from their dashboard. They show on the next login." },
		{ "SOP_CfgGadgetKpiHelp", "Pedidos de venta de hoy, facturado del mes, pedidos por entregar y actividades pendientes.", "Today's sales orders, invoiced this month, orders to deliver and pending activities." },
		{ "SOP_CfgGadgetPendingHelp", "Últimos documentos sin completar. Un clic abre el documento.", "Latest documents not completed yet. A click opens the document." },
		{ "SOP_CfgGadgetPerformanceHelp", "Las metas de Performance como barras de progreso.", "Performance goals as progress bars." },
		{ "SOP_CfgGadgetInSystemTip", "Dado de alta en System para todas las empresas", "Registered in System for every tenant" },
		{ "SOP_CfgGadgetInSystem", "dado de alta en System", "registered in System" },
		{ "SOP_CfgInvalidColor", "Los colores van en hexadecimal: #RGB o #RRGGBB.", "Colors go in hex: #RGB or #RRGGBB." },
		{ "SOP_CfgModernLoginName", "Login moderno", "Modern login" },
		{ "SOP_CfgSaved", "Guardado. Color de acento: al recargar el navegador (Ctrl+Shift+R). Modo oscuro y gadgets: al volver a iniciar sesión.", "Saved. Accent color: after a browser reload (Ctrl+Shift+R). Dark mode and gadgets: on the next login." },
		{ "SOP_CfgSavedNotification", "Configuración guardada", "Configuration saved" },
	};

	/** AD_Message value -> {Spanish, English} */
	private static final Map<String, String[]> DEFAULTS = new HashMap<String, String[]>();
	static {
		for (String[] message : MESSAGES)
			DEFAULTS.put(message[0], new String[] { message[1], message[2] });
	}

	/** Static methods only */
	private ThemeMessages() {
	}

	/**
	 * @param AD_Language language of the session
	 * @param AD_Message  message value (SOP_Cfg*)
	 * @param args        values for the {0}, {1}... placeholders of the text
	 * @return the translated message, else the default text of the language
	 */
	public static String get(String AD_Language, String AD_Message, Object... args) {
		String text = null;
		// hasTranslation does not log a warning for a missing message, as getMsg does
		if (Msg.hasTranslation(AD_Language, AD_Message)) {
			text = Msg.getMsg(AD_Language, AD_Message);
			// an untranslated _Trl row holds a copy of the base text
			String base = Language.getBaseAD_Language();
			if (!base.equals(AD_Language) && text.equals(Msg.getMsg(base, AD_Message)))
				text = null;
		}
		if (text == null) {
			String[] defaults = DEFAULTS.get(AD_Message);
			if (defaults == null)
				return AD_Message;
			text = AD_Language != null && AD_Language.startsWith("es") ? defaults[0] : defaults[1];
		}
		if (args == null || args.length == 0)
			return text;
		return new MessageFormat(text, Language.getLocale(AD_Language)).format(args);
	}
}
