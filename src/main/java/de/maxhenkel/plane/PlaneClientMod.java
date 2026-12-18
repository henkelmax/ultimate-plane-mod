package de.maxhenkel.plane;

import de.maxhenkel.plane.entity.render.BushPlaneModel;
import de.maxhenkel.plane.entity.render.CargoPlaneModel;
import de.maxhenkel.plane.entity.render.PlaneModel;
import de.maxhenkel.plane.entity.render.TransporterPlaneModel;
import de.maxhenkel.plane.events.KeyEvents;
import de.maxhenkel.plane.events.RenderEvents;
import de.maxhenkel.plane.gui.ContainerPlane;
import de.maxhenkel.plane.gui.PlaneScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.sdl.SDLScancode;

@Mod(value = PlaneMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = PlaneMod.MODID, value = Dist.CLIENT)
public class PlaneClientMod {

    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(PlaneMod.MODID);
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(PlaneMod.MODID);

    public static KeyMapping.Category KEY_CATEGORY_PLANE;
    public static KeyMapping PLANE_KEY;
    public static KeyMapping FORWARD_KEY;
    public static KeyMapping BACK_KEY;
    public static KeyMapping LEFT_KEY;
    public static KeyMapping RIGHT_KEY;
    public static KeyMapping UP_KEY;
    public static KeyMapping DOWN_KEY;
    public static KeyMapping START_KEY;
    public static KeyMapping BRAKE_KEY;

    public PlaneClientMod(IEventBus eventBus) {
        ENTITY_RENDERERS.register(eventBus);
        MENU_SCREENS.register(eventBus);

        ENTITY_RENDERERS.registerRenderer(PlaneMod.PLANE_ENTITY_TYPE, PlaneModel::new);
        ENTITY_RENDERERS.registerRenderer(PlaneMod.CARGO_PLANE_ENTITY_TYPE, CargoPlaneModel::new);
        ENTITY_RENDERERS.registerRenderer(PlaneMod.TRANSPORTER_PLANE_ENTITY_TYPE, TransporterPlaneModel::new);
        ENTITY_RENDERERS.registerRenderer(PlaneMod.BUSH_PLANE_ENTITY_TYPE, BushPlaneModel::new);

        MENU_SCREENS.<ContainerPlane, PlaneScreen>registerScreen(PlaneMod.PLANE_CONTAINER_TYPE, PlaneScreen::new);
    }

    @SubscribeEvent
    static void clientSetup(FMLClientSetupEvent event) {
        NeoForge.EVENT_BUS.register(new KeyEvents());
        NeoForge.EVENT_BUS.register(new RenderEvents());
    }

    @SubscribeEvent
    static void onRegisterKeyBinds(RegisterKeyMappingsEvent event) {
        KEY_CATEGORY_PLANE = new KeyMapping.Category(Identifier.fromNamespaceAndPath(PlaneMod.MODID, "plane"));
        event.registerCategory(KEY_CATEGORY_PLANE);
        PLANE_KEY = new KeyMapping("key.plane", SDLScancode.SDL_SCANCODE_P, KEY_CATEGORY_PLANE);
        FORWARD_KEY = new KeyMapping("key.plane_add_thrust", SDLScancode.SDL_SCANCODE_I, KEY_CATEGORY_PLANE);
        BACK_KEY = new KeyMapping("key.plane_remove_thrust", SDLScancode.SDL_SCANCODE_K, KEY_CATEGORY_PLANE);
        LEFT_KEY = new KeyMapping("key.plane_left", SDLScancode.SDL_SCANCODE_A, KEY_CATEGORY_PLANE);
        RIGHT_KEY = new KeyMapping("key.plane_right", SDLScancode.SDL_SCANCODE_D, KEY_CATEGORY_PLANE);
        UP_KEY = new KeyMapping("key.plane_up", SDLScancode.SDL_SCANCODE_S, KEY_CATEGORY_PLANE);
        DOWN_KEY = new KeyMapping("key.plane_down", SDLScancode.SDL_SCANCODE_W, KEY_CATEGORY_PLANE);
        START_KEY = new KeyMapping("key.plane_start", SDLScancode.SDL_SCANCODE_R, KEY_CATEGORY_PLANE);
        BRAKE_KEY = new KeyMapping("key.plane_brake", SDLScancode.SDL_SCANCODE_B, KEY_CATEGORY_PLANE);

        event.register(PLANE_KEY);
        event.register(FORWARD_KEY);
        event.register(BACK_KEY);
        event.register(LEFT_KEY);
        event.register(RIGHT_KEY);
        event.register(UP_KEY);
        event.register(DOWN_KEY);
        event.register(START_KEY);
        event.register(BRAKE_KEY);
    }
}
