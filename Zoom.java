package vn.lily.dialogue;

import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.world.entity.player.Abilities;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

// 1.21.11 Mojang mappings. Only change the client FOV reference, never the live abilities.
final class Zoom {
 static ClientboundPlayerAbilitiesPacket packet(Abilities live,float strength){
  if(strength<=0)return new ClientboundPlayerAbilitiesPacket(live);
  Abilities view=new Abilities();
  view.apply(live.pack());
  view.setWalkingSpeed(live.getWalkingSpeed()/(1f-2f*Math.clamp(strength,0f,.40f)));
  return new ClientboundPlayerAbilitiesPacket(view);
 }
 static void send(Player player,float strength){
  var handle=((CraftPlayer)player).getHandle();
  handle.connection.send(packet(handle.getAbilities(),strength));
 }
}
