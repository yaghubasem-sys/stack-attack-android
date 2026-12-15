package com.rebuild.stackattack;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.Random;

/** Standalone Android prototype. This is a recreation prototype, not the original Siemens game. */
public class GameView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rng = new Random();
    private final int N=7;
    private final int[][] board = new int[N][N];
    private int px=3, py=3, score=0, lives=3, drops=0;
    private float scale=1, ox=0, oy=0;
    private boolean started=false, gameOver=false;
    private final RectF[] controls = new RectF[5];
    private String message="برای شروع، صفحه را لمس کن";

    public GameView(Context c) { super(c); setFocusable(true); initBoard(); }
    private void initBoard(){
        for(int y=0;y<N;y++) for(int x=0;x<N;x++) board[y][x]=(rng.nextFloat()<.20f?1+rng.nextInt(3):0);
        board[py][px]=0;
    }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w=getWidth(), h=getHeight();
        c.drawColor(Color.rgb(12,18,29));
        scale=Math.min(w/360f,h/640f); ox=(w-360*scale)/2; oy=(h-640*scale)/2;
        c.save(); c.translate(ox,oy); c.scale(scale,scale);
        p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));
        p.setTextSize(22); c.drawText("STACK ATTACK ADVANCED",180,35,p);
        p.setTextSize(13); p.setColor(Color.LTGRAY); c.drawText("Android edition",180,55,p);
        p.setColor(0xff26364a); c.drawRoundRect(20,75,340,455,18,18,p);
        drawBoard(c);
        p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.LEFT); p.setTextSize(17);
        c.drawText("Score: "+score,25,485,p); c.drawText("Lives: "+lives,245,485,p);
        p.setTextAlign(Paint.Align.CENTER); p.setTextSize(13); p.setColor(0xffd5e0ed); c.drawText(message,180,510,p);
        drawControls(c);
        if(!started||gameOver){
            p.setColor(0xdd080d16); c.drawRoundRect(30,205,330,395,18,18,p);
            p.setColor(Color.WHITE); p.setTextSize(22); c.drawText(gameOver?"GAME OVER":"READY?",180,250,p);
            p.setTextSize(14); c.drawText("Push matching boxes together",180,280,p);
            p.setColor(0xffffc34d); c.drawRoundRect(100,310,260,360,12,12,p);
            p.setColor(Color.BLACK); p.setTextSize(18); c.drawText("START",180,342,p);
        }
        c.restore();
        if(started&&!gameOver) postInvalidateDelayed(100);
    }
    private void drawBoard(Canvas c) {
        for(int sum=0;sum<2*N-1;sum++) for(int y=0;y<N;y++){
            int x=sum-y; if(x<0||x>=N) continue;
            float cx=180+(x-y)*19, cy=255+(x+y)*11;
            Path tile=new Path(); tile.moveTo(cx,cy-10); tile.lineTo(cx+19,cy); tile.lineTo(cx,cy+10); tile.lineTo(cx-19,cy); tile.close();
            p.setColor(0xff45566b); c.drawPath(tile,p);
            int v=board[y][x];
            if(v>0){ p.setColor(v==1?0xffd94b43:v==2?0xff3d91dc:0xff55b96a); c.drawRoundRect(cx-13,cy-27,cx+13,cy-2,5,5,p); p.setColor(0x55ffffff); c.drawLine(cx-8,cy-23,cx+7,cy-23,p); }
            if(x==px&&y==py){ p.setColor(0xffffd6a0); c.drawCircle(cx,cy-30,7,p); p.setColor(0xffe64c42); c.drawRoundRect(cx-8,cy-24,cx+8,cy-8,5,5,p); }
        }
    }
    private void drawControls(Canvas c){
        String[] labels={"◀","▶","▲","▼","PUSH"};
        float[][] pos={{55,565},{145,565},{235,565},{325,565},{180,615}};
        for(int i=0;i<5;i++){ RectF r=new RectF(pos[i][0]-29,pos[i][1]-22,pos[i][0]+29,pos[i][1]+22); controls[i]=r; p.setColor(0xff344a63); c.drawRoundRect(r,10,10,p); p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(i==4?13:24); c.drawText(labels[i],pos[i][0],pos[i][1]+8,p); }
    }
    private void move(int dx,int dy){
        if(!started||gameOver)return;
        int nx=px+dx,ny=py+dy; if(nx<0||ny<0||nx>=N||ny>=N)return;
        if(board[ny][nx]>0){
            int bx=nx+dx,by=ny+dy; if(bx<0||by<0||bx>=N||by>=N||board[by][bx]!=0){message="Blocked";return;}
            board[by][bx]=board[ny][nx]; board[ny][nx]=0; checkGroups(bx,by);
        }
        px=nx; py=ny; invalidate();
    }
    private void checkGroups(int x,int y){
        int color=board[y][x]; if(color==0)return;
        boolean[][] seen=new boolean[N][N]; int[] qx=new int[N*N],qy=new int[N*N]; int a=0,b=0;
        qx[b]=x; qy[b++]=y; seen[y][x]=true;
        while(a<b){int xx=qx[a],yy=qy[a++]; int[][] ds={{1,0},{-1,0},{0,1},{0,-1}};
            for(int[]d:ds){int nx=xx+d[0],ny=yy+d[1]; if(nx>=0&&ny>=0&&nx<N&&ny<N&&!seen[ny][nx]&&board[ny][nx]==color){seen[ny][nx]=true;qx[b]=nx;qy[b++]=ny;}}
        }
        if(b>=3){for(int i=0;i<b;i++)board[qy[i]][qx[i]]=0;score+=b*100;message="Combo! +"+(b*100);}
    }
    private void drop(){
        int col=rng.nextInt(N); int row=0;
        while(row<N&&board[row][col]==0)row++;
        if(row>0)board[row-1][col]=1+rng.nextInt(3);
        else {lives--; if(lives<=0)gameOver=true;}
        drops++; invalidate();
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(e.getAction()!=MotionEvent.ACTION_UP)return true;
        float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;
        if(!started||gameOver){started=true;gameOver=false;score=0;lives=3;drops=0;px=3;py=3;initBoard();message="Push matching boxes together";invalidate();return true;}
        for(int i=0;i<controls.length;i++) if(controls[i]!=null&&controls[i].contains(x,y)){
            switch(i){case 0:move(-1,0);break;case 1:move(1,0);break;case 2:move(0,-1);break;case 3:move(0,1);break;case 4:drop();break;}
            return true;
        }
        return true;
    }
}
