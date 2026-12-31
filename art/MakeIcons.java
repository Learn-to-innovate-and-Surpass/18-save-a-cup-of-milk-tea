import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Pixel artwork for the app icon and calendar stamps. Run with java art/MakeIcons.java. */
public class MakeIcons {
    static final String[] drink = {
        "              ###     ",
        "             #GG#     ",
        "             #GG#     ",
        "            #GG#      ",
        "       ######GG#      ",
        "     ##WWWWW#G###     ",
        "    #WWWWWCCCCCCC#    ",
        "   #WWCCCCCCCCCCCS#   ",
        "  ##################  ",
        " #WWWWWWWWWWWWWWWWCS# ",
        " #CCCCCCCCCCCCCCCSSS# ",
        "  ##################  ",
        "   #WYYYYYYYYYYYAO#   ",
        "   #WYYAPPYYPPYAAO#   ",
        "   #WYAPRRPPPRPAAO#   ",
        "   #WYAPRPRRRRPAAO#   ",
        "   #WYAPRRRRRRPAAO#   ",
        "    #YYAPRRRRPAAO#    ",
        "    #WYAAAPPAAYAO#    ",
        "    #WYYAAAAAYYYO#    ",
        "    #WY##AAYYY##O#    ",
        "    #SY##YY##Y##O#    ",
        "    #SYYYAY##AYYO#    ",
        "     #O##YYAY##O#     ",
        "     #O##Y##Y##O#     ",
        "     #SYYY##YYYS#     ",
        "      ##########      "
    };
    static int color(char c) {
        switch (c) {
            case '#': return 0xff4B2C1C;
            case 'G': return 0xff4BA978;
            case 'W': return 0xfffffff9;
            case 'C': return 0xffFFF4D6;
            case 'S': return 0xffD89A56;
            case 'Y': return 0xffFFDA8B;
            case 'O': return 0xffD5752E;
            case 'A': return 0xffFFBD61;
            case 'P': return 0xffD84028;
            case 'R': return 0xffFF7553;
            default: return 0;
        }
    }
    static void dot(Graphics2D g, int x, int y, int n) {
        g.setColor(new Color(0xFFDA6A));
        g.fillRect(x-n,y-3*n,2*n,6*n);
        g.fillRect(x-3*n,y-n,6*n,2*n);
        g.setColor(Color.WHITE);
        g.fillRect(x-n,y-n,2*n,2*n);
    }
    public static void main(String[] args) throws Exception {
        Path res=Paths.get("app","src","main","res");
        BufferedImage b=new BufferedImage(22,27,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<drink.length;y++) {
            if (drink[y].length()!=22) throw new IllegalArgumentException("Row "+y);
            for(int x=0;x<22;x++) b.setRGB(x,y,color(drink[y].charAt(x)));
        }
        ImageIO.write(b,"png",res.resolve("drawable-nodpi/tea.png").toFile());
        for(boolean adaptive: new boolean[]{false,true}) {
            int size=adaptive?432:192, k=adaptive?9:5;
            BufferedImage icon=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=icon.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if(!adaptive) {
                g.setColor(new Color(0x246249));
                g.fillRoundRect(4,4,size-8,size-8,54,54);
            }
            g.translate(size/2, size/2);
            g.setColor(new Color(0x1E4836));
            g.fillOval(-k*9,11*k,18*k,4*k);
            g.drawImage(b, -11*k, -14*k,22*k,27*k,null);
            dot(g,-8*k,-8*k,k);
            dot(g,10*k,4*k,k*3/4);
            g.dispose();
            ImageIO.write(icon,"png", res.resolve(adaptive?"drawable-nodpi/foreground.png":"mipmap-xxxhdpi/ic_launcher.png").toFile());
        }
    }
}
