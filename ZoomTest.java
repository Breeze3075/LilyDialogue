package vn.lily.dialogue;
import net.minecraft.world.entity.player.Abilities;
public class ZoomTest {
 public static void main(String[] args) {
  for(float speed:new float[]{.08f,.1f,.15f}) for(float amount:new float[]{.05f,.2f,.4f}){
   Abilities live=new Abilities();
   live.setWalkingSpeed(speed);live.setFlyingSpeed(.04f);
   live.invulnerable=true;live.mayfly=true;live.flying=true;live.instabuild=true;
   var view=Zoom.packet(live,amount);
   if(live.getWalkingSpeed()!=speed || !view.isInvulnerable() || !view.canFly() || !view.isFlying() || !view.canInstabuild() || view.getFlyingSpeed()!=.04f)throw new AssertionError();
   if(Math.abs((speed/view.getWalkingSpeed()+1)*.5-(1-amount))>.00001)throw new AssertionError();
   live.setWalkingSpeed(.125f);live.flying=false;
   var restore=Zoom.packet(live,0);
   if(restore.getWalkingSpeed()!=.125f || restore.isFlying())throw new AssertionError();
  }
  System.out.println("9 zoom and restore cases OK");
 }
}
