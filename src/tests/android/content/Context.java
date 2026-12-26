package android.content;
import java.io.File;
public class Context {public File getExternalFilesDir(String any){return new File("testroot");} public File getFilesDir(){return new File("testroot");}}
