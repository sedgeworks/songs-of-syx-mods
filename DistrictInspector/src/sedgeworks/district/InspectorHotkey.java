package sedgeworks.district;

import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.misc.ACTION;
import util.gui.misc.GButt;
import view.keyboard.KEYS;
import view.keyboard.KeyButt;
import view.main.VIEW;

/** Uses the game's own key registration, rebinding, conflicts and settings persistence. */
final class InspectorHotkey {
    static final String CODE = "SEDGE_DISTRICT_INSPECTOR";
    static final String NAME = "District Inspector";
    static final String DESC = "Inspect jobs and housing in a rectangle. Read only.";
    static final ACTION OPEN = () -> {
        VIEW.inters().popup.close();
        VIEW.s().tools.place(new InspectorTool());
    };
    static CLICKABLE wrap(CLICKABLE button) {
        // The native overload with no key/mod defaults is deliberately unbound.
        return KeyButt.wrap(OPEN, button, KEYS.SETT(), CODE, NAME, DESC);
    }
    static void register() {
        // KEYs.readSettings loads mappings immediately afterwards. The same key is
        // reused by the wrapped real menu button when that panel is first opened.
        wrap(new GButt.ButtPanel(NAME));
    }
}

