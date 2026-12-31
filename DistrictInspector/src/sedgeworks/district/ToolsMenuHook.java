package sedgeworks.district;
import init.sprite.SPRITES;
import snake2d.util.gui.GUI_BOX;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.gui.renderable.RENDEROBJ;
import util.gui.misc.GButt;
import view.main.VIEW;
import vizardalpha.polyphon.api.At;
import vizardalpha.polyphon.api.Inject;
import vizardalpha.polyphon.api.Mixin;

@Mixin(target = "view.sett.ui.bottom.Inter")
public final class ToolsMenuHook {
    private static Object installedMenu;
    @Inject(method="set", params={CLICKABLE.class, CLICKABLE.class}, at=At.HEAD, require=true)
    public void districtInspectorMenu(Object self, CLICKABLE trigger, CLICKABLE panel) {
        if (panel == installedMenu || !panel.getClass().getName().equals("view.sett.ui.bottom.Options")) return;
        try {
            GuiSection grid = (GuiSection) panel;
            int left = Integer.MAX_VALUE, bottom = Integer.MIN_VALUE;
            for (RENDEROBJ element : grid.elements()) {
                left = Math.min(left, element.body().x1());
                bottom = Math.max(bottom, element.body().y2());
            }
            if (left == Integer.MAX_VALUE) return;
            GButt.ButtPanel inspector = new GButt.ButtPanel("District Inspector") {
                @Override protected void clickA() {
                    VIEW.inters().popup.close();
                    VIEW.s().tools.place(new InspectorTool());
                }
                @Override public void hoverInfoGet(GUI_BOX box) {
                    box.text("Inspect jobs and housing in a rectangle. Read only.");
                }
            };
            inspector.icon(SPRITES.icons().m.citizen);
            inspector.setDim(350, 44);
            inspector.body().moveX1(left).moveY1(bottom);
            grid.add(inspector);
            grid.body().incrH(8);
            installedMenu = panel;
        } catch (RuntimeException | LinkageError ex) {
            InspectorScript.logFailure(ex);
        }
    }
}

