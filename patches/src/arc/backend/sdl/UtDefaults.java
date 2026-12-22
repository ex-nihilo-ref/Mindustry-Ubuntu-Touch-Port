/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Ubuntu Touch addition (not part of Arc): lighter graphics settings, applied once on first start.
 */
package arc.backend.sdl;

import arc.*;
import mindustry.*;
import mindustry.game.EventType.*;

final class UtDefaults{
    /** Raise the number to apply the values again after changing them. */
    private static final String marker = "ut-perf-defaults-1";

    static void register(){
        //ClientLoadEvent: settings have been loaded and the renderer exists
        Events.on(ClientLoadEvent.class, e -> {
            if(Core.settings.getBool(marker, false)) return;

            for(String name : new String[]{"bloom", "animatedwater", "atmosphere", "drawlight",
                "effects", "destroyedblocks", "showweather"}){
                Core.settings.put(name, false);
            }
            Core.settings.put("fpscap", 60);
            Vars.renderer.toggleBloom(false); //bloom was already set up, so switch it off now

            Core.settings.put(marker, true);
            Core.settings.forceSave();
        });
    }
}
