package studio.cloudhopper.game;
import java.io.*;
class Fork{
 static void copy(Flight a,Flight f)throws Exception{
   ByteArrayOutputStream os=new ByteArrayOutputStream(30000);
   Checkpoint c=new Checkpoint(null,new DataOutputStream(os));a.checkpoint(c);a.motionState(c);
   c=new Checkpoint(new DataInputStream(new ByteArrayInputStream(os.toByteArray())),null);f.checkpoint(c);f.motionState(c);
   f.heldRoll=a.heldRoll;f.trimInput=a.trimInput;f.steered=a.steered;f.pressed=a.pressed;f.auroraTime=a.auroraTime;
 }
}
