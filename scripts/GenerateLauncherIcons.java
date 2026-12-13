import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import javax.imageio.ImageIO;

/** Deterministic Android resource sizing of the owner-supplied artwork, never an AI redraw. */
public class GenerateLauncherIcons {
    static final Path ROOT=Path.of("");
    static final String EXPECTED="a03efffb273246aa1a4e02e5f9a989257067e9262a85a79505bfe746a94a8477";
    // Symbol ends before y=521; the separate wordmark starts near y=550.
    static final Rectangle CROP=new Rectangle(400,40,810,500);
    static BufferedImage crop,mono;
    static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    static void save(BufferedImage image,String file)throws Exception {Path p=ROOT.resolve(file);Files.createDirectories(p.getParent());if(!ImageIO.write(image,"png",p.toFile()))throw new IOException("No PNG writer");}
    static BufferedImage render(BufferedImage art,int size,double canvasUnits,boolean white){
        BufferedImage out=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);Graphics2D g=out.createGraphics();
        if(white){g.setColor(Color.WHITE);g.fillRect(0,0,size,size);}
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        double scale=(60.0/canvasUnits)*size/art.getWidth();
        g.drawRenderedImage(art,new AffineTransform(scale,0,0,scale,(size-art.getWidth()*scale)/2,(size-art.getHeight()*scale)/2));g.dispose();return out;
    }
    static boolean red(int rgb){int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;return r>g+35&&r>b+35;}
    static Shape mask(int n,int type){
        if(type==0)return new Ellipse2D.Double(0,0,n,n);
        if(type==1){Path2D p=new Path2D.Double();for(int i=0;i<=720;i++){double a=i*Math.PI/360,x=Math.cos(a),y=Math.sin(a);double px=n/2.0+n/2.0*Math.copySign(Math.sqrt(Math.abs(x)),x),py=n/2.0+n/2.0*Math.copySign(Math.sqrt(Math.abs(y)),y);if(i==0)p.moveTo(px,py);else p.lineTo(px,py);}p.closePath();return p;}
        if(type==2)return new RoundRectangle2D.Double(0,0,n,n,n*.38,n*.38);
        Path2D p=new Path2D.Double();p.moveTo(n/2.0,0);p.curveTo(n*.78,0,n,n*.22,n,n*.50);p.lineTo(n,n);p.lineTo(n*.50,n);p.curveTo(n*.22,n,0,n*.78,0,n*.50);p.curveTo(0,n*.22,n*.22,0,n*.50,0);p.closePath();return p;
    }
    static BufferedImage clipped(BufferedImage in,Shape shape){BufferedImage out=new BufferedImage(in.getWidth(),in.getHeight(),BufferedImage.TYPE_INT_ARGB);Graphics2D g=out.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setClip(shape);g.drawImage(in,0,0,null);g.dispose();return out;}
    public static void main(String[] args)throws Exception{
        Path source=ROOT.resolve("artwork/launcher/original-logo.jpeg");
        if(!hash(Files.readAllBytes(source)).equals(EXPECTED))throw new IllegalStateException("Original source differs; review before generating assets");
        BufferedImage original=ImageIO.read(source.toFile());if(original.getWidth()!=1600||original.getHeight()!=900)throw new IllegalStateException("Unexpected source dimensions");
        crop=original.getSubimage(CROP.x,CROP.y,CROP.width,CROP.height);
        save(crop,"artwork/launcher/symbol-source-crop.png");
        BufferedImage reread=ImageIO.read(ROOT.resolve("artwork/launcher/symbol-source-crop.png").toFile());
        for(int y=0;y<CROP.height;y++)for(int x=0;x<CROP.width;x++)if(reread.getRGB(x,y)!=original.getRGB(CROP.x+x,CROP.y+y))throw new IllegalStateException("Crop changed source pixels");
        mono=new BufferedImage(crop.getWidth(),crop.getHeight(),BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<mono.getHeight();y++)for(int x=0;x<mono.getWidth();x++)mono.setRGB(x,y,red(crop.getRGB(x,y))?0xff000000:0);
        save(render(crop,432,108,false),"app/src/main/res/drawable-nodpi/ic_launcher_foreground.png");
        save(render(mono,432,108,false),"app/src/main/res/drawable-nodpi/ic_launcher_monochrome.png");
        String[] densities={"mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi"};int[] sizes={48,72,96,144,192};
        for(int i=0;i<sizes.length;i++){
            BufferedImage image=render(crop,sizes[i],72,true);
            save(image,"app/src/main/res/mipmap-"+densities[i]+"/ic_launcher.png");
            save(clipped(image,mask(sizes[i],0)),"app/src/main/res/mipmap-"+densities[i]+"/ic_launcher_round.png");
        }
        int[] previewSizes={32,48,96,192};String[] names={"Circle","Squircle","Rounded square","Teardrop"};
        BufferedImage board=new BufferedImage(1100,910,BufferedImage.TYPE_INT_RGB);Graphics2D g=board.createGraphics();g.setColor(new Color(0xe9edf1));g.fillRect(0,0,1100,910);g.setColor(Color.BLACK);g.setFont(new Font("SansSerif",Font.BOLD,24));g.drawString("Original supplied symbol • deterministic resource renders",28,36);g.setFont(new Font("SansSerif",Font.PLAIN,16));
        for(int m=0;m<4;m++){int x=28+m*270;g.drawString(names[m],x,78);int y=108;for(int n:previewSizes){BufferedImage im=render(crop,n,72,true);int before=0,after=0;BufferedImage clipped=clipped(im,mask(n,m));for(int yy=0;yy<n;yy++)for(int xx=0;xx<n;xx++){if(red(im.getRGB(xx,yy)))before++;if((clipped.getRGB(xx,yy)>>>24)>0&&red(clipped.getRGB(xx,yy)))after++;}if(before!=after)throw new IllegalStateException("Mask clips original red geometry: "+names[m]+" "+n);g.drawImage(clipped,x,y,null);g.drawString(n+" × "+n+" actual pixels",x,y+n+24);y+=n+60;}}
        g.drawString("White source background retained. Shape masks simulated; Android renders checked separately.",28,874);g.dispose();save(board,"docs/branding/rendered/original-symbol-masks.png");
        System.out.println("Verified original SHA256 "+EXPECTED);
        System.out.println("Lossless source-region crop: x400,y40,width810,height500; decoded RGB equality verified for all405000pixels.");
        System.out.println("Uniform scaling only; white source background retained; no RGB palette changes/background removal/redraw.");
        System.out.println("Adaptive432px canvas:108units; artwork60units wide. Legacy:72unit canvas, artwork60units wide.");
        System.out.println("4 simulated masks ×4 actual sizes: no red source geometry clipped. Native Android checks still required.");
        System.out.println("Monochrome is optional system-tint alpha silhouette from original red support; normal artwork colours are unchanged.");
    }
}
