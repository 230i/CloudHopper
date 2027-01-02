package studio.cloudhopper.game;

import java.io.*;

/** Symmetric primitive codec. Maps and decoded textures never enter a save. */
final class Checkpoint {
    final DataInputStream in;
    final DataOutputStream out;
    Checkpoint(DataInputStream input,DataOutputStream output){in=input;out=output;}
    boolean value(boolean v)throws IOException{if(in!=null)return in.readBoolean();out.writeBoolean(v);return v;}
    int value(int v)throws IOException{if(in!=null)return in.readInt();out.writeInt(v);return v;}
    long value(long v)throws IOException{if(in!=null)return in.readLong();out.writeLong(v);return v;}
    float value(float v)throws IOException{
        if(in==null)out.writeFloat(v);else v=in.readFloat();
        if(!Float.isFinite(v))throw new IOException();return v;
    }
    double value(double v)throws IOException{
        if(in==null)out.writeDouble(v);else v=in.readDouble();
        if(!Double.isFinite(v))throw new IOException();return v;
    }
    byte[] scratch;
    void array(int[] a)throws IOException{
        if(in!=null||scratch==null||a.length<128){
            for(int i=0;i<a.length;i++)a[i]=value(a[i]);
            return;
        }
        // Preserve the existing big-endian byte stream with a handful of
        // writes instead of a synchronized call per pickup on the UI thread.
        int n=0;
        for(int v:a){
            scratch[n++]=(byte)(v>>>24);scratch[n++]=(byte)(v>>>16);
            scratch[n++]=(byte)(v>>>8);scratch[n++]=(byte)v;
            if(n==scratch.length){out.write(scratch);n=0;}
        }
        if(n>0)out.write(scratch,0,n);
    }
    void array(double[] a)throws IOException{for(int i=0;i<a.length;i++)a[i]=value(a[i]);}
    void array(float[] a)throws IOException{for(int i=0;i<a.length;i++)a[i]=value(a[i]);}
}
