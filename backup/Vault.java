import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;
// JDK 17. File header is a 16-byte salt followed by a 12-byte GCM nonce.
class Vault {
    static String[] names={"test.p12","pass","module.pem","module.pass"};
    static byte[] crypt(int op, byte[] header, byte[] data, char[] password) throws Exception {
        var spec=new PBEKeySpec(password,Arrays.copyOf(header,16),600000,256);
        var k=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec);
        var c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(op,new SecretKeySpec(k.getEncoded(),"AES"),new GCMParameterSpec(128,header,16,12));
        c.updateAAD(header);
        return c.doFinal(data);
    }
    public static void main(String[] args)throws Exception {
        var dir=Path.of(args[1]);var vault=Path.of(args[2]);
        char[] password=Files.readString(Path.of(args[3])).trim().toCharArray();
        if(password.length<32)throw new IllegalArgumentException();
        if(args[0].equals("pack")){
            byte[] header=new SecureRandom().generateSeed(28);
            var raw=new ByteArrayOutputStream();var out=new DataOutputStream(raw);
            for(var n:names){byte[] b=Files.readAllBytes(dir.resolve(n));out.writeInt(b.length);out.write(b);}
            try(var f=Files.newOutputStream(vault,StandardOpenOption.CREATE_NEW)){
                f.write(header);f.write(crypt(Cipher.ENCRYPT_MODE,header,raw.toByteArray(),password));
            }
        }
        var in=Files.newInputStream(vault);var h=in.readNBytes(28);
        var decoded=new DataInputStream(new ByteArrayInputStream(crypt(Cipher.DECRYPT_MODE,h,in.readAllBytes(),password)));
        if(args[0].equals("restore"))Files.createDirectory(dir);
        for(var n:names){var b=decoded.readNBytes(decoded.readInt());var p=dir.resolve(n);
            if(args[0].equals("restore"))Files.write(p,b,StandardOpenOption.CREATE_NEW);
            if(!Arrays.equals(b,Files.readAllBytes(p)))throw new IOException(n);
        }
        if(decoded.read()!=-1)throw new IOException();System.out.println("PASS verified all four files");
    }
}
