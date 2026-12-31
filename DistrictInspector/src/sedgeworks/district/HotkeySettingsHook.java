package sedgeworks.district;

import vizardalpha.polyphon.api.At;
import vizardalpha.polyphon.api.Inject;
import vizardalpha.polyphon.api.Mixin;

@Mixin(target="view.keyboard.KEYS")
public final class HotkeySettingsHook {
    @Inject(method="readSettings", descriptor="()V", at=At.HEAD, require=true)
    public void districtInspectorRegisterKey(Object self) {
        try { InspectorHotkey.register(); }
        catch (RuntimeException | LinkageError ex) { InspectorScript.logFailure(ex); }
    }
}

