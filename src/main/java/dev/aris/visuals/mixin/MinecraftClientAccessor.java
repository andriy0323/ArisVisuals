package dev.aris.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes a setter for {@link MinecraftClient#getSession()}'s backing field so
 * the Alt Manager can swap the current session without restarting the launcher.
 *
 * <p>The vanilla field is {@code private final} — {@link Mutable} strips the
 * {@code final} modifier so the {@link Accessor} setter is legal.</p>
 */
@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
    @Mutable
    @Accessor("session")
    void aris$setSession(Session session);
}
