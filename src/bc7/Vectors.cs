using System;
using System.IO;
class Vectors {
    static void Reject(int size,int w,int h,int levels) {
        try { InkBC7.Decode(new byte[size],w,h,levels); }
        catch(InvalidDataException) { return; }
        throw new Exception("Invalid texture accepted");
    }
    static void Main(string[] args) {
        Reject(15,4,4,1); Reject(17,4,4,1); Reject(32,1,1,2);
        Reject(16,0,1,1); Reject(16,1,1,0); Reject(16,16385,1,1);
        var bytes = InkBC7.Decode(File.ReadAllBytes(args[0]),int.Parse(args[1]),int.Parse(args[2]),int.Parse(args[3]));
        File.WriteAllBytes(args[4],bytes);
    }
}
