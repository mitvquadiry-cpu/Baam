package ir.baam.demo;
import android.content.Context;
import android.graphics.*;
import android.view.View;


final class BaamArt extends View {
 final int icon,color;final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
 static final String[] outlines={"M3,10 L12,3 L21,10 V21 H15 V14 H9 V21 H3 Z","M3,21 H21 M5,21 V4 H14 V21 M14,10 H20 V21 M8,8 H10 M8,12 H10 M8,16 H10","M3,6 L17,3 V7 M3,6 V20 H21 V7 H3 M21,12 H15 V16 H21","M4,10 L18,4 V19 L4,14 Z M6,15 L8,21 H11 L9,16 M21,10 V14","M4,6 H20 M4,12 H20 M4,18 H15"};
 BaamArt(Context c,int i,int ink){super(c);icon=i;color=ink;}
 protected void onDraw(Canvas c){super.onDraw(c);Paint p=brush;
  if(icon>=0){float z=Math.min(getWidth(),getHeight())/24f;c.translate((getWidth()-24*z)/2,0);c.scale(z,z);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.85f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(color);c.drawPath(androidxFree(outlines[icon]),p);return;}
  c.scale(getWidth()/340f,getHeight()/180f);p.setColor(0x14ffffff);c.drawCircle(57,153,120,p);c.drawCircle(57,153,91,p);p.setColor(0xffabf4dc);c.drawCircle(45,43,14,p);
  int[] heights={90,61,108,78,123};for(int i=0;i<5;i++){int x=i*29-7,y=heights[i];p.setColor(new int[]{0xff5056af,0xff272b78,0xff7473dc,0xff393892,0xff26286c}[i]);c.drawRoundRect(x,y,x+34,187,4,4,p);for(int r=y+10;r<175;r+=14)for(int j=0;j<2;j++){p.setColor((r+j+i)%5==0?0xffffde94:0x55e1eaff);c.drawRoundRect(x+7+j*12,r,x+13+j*12,r+7,1,1,p);}}
  p.setColor(0xff68d6bb);for(int i=0;i<4;i++)c.drawCircle(17+i*34,180,12+i%2*6,p);
 }
 private Path androidxFree(String data){Path path=new Path();float x=0,y=0;for(String part:data.split(" ")){char op=part.charAt(0);if(op=='Z'){path.close();continue;}String[] a=part.substring(1).split(",");if(op=='V')y=Float.parseFloat(a[0]);else x=Float.parseFloat(a[0]);if(a.length==2)y=Float.parseFloat(a[1]);if(op=='M')path.moveTo(x,y);else path.lineTo(x,y);}return path;}
}
