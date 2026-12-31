import com.ars.live.Model; import java.io.*;
public class Parity { public static void main(String[] x) throws Exception {
  Model m=new Model(new FileInputStream("assets/forest.bin")); BufferedReader r=new BufferedReader(new FileReader("parity.txt")); String l; double worst=0;
  while((l=r.readLine())!=null){String[] s=l.split(" "); double[][][] d=new double[3][128][3]; int o=0;
    for(int k=0;k<3;k++)for(int i=0;i<128;i++)for(int j=0;j<3;j++)d[k][i][j]=Double.parseDouble(s[o++]);
    float[] p=m.predict(d[0],d[1],d[2]); for(int c=0;c<5;c++)worst=Math.max(worst,Math.abs(p[c]-Double.parseDouble(s[o++])));}
  System.out.println("max diff "+worst); }}
