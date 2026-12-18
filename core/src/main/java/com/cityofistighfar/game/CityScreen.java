package com.cityofistighfar.game;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.*;
import com.badlogic.gdx.graphics.g3d.environment.*;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import java.util.*;

public class CityScreen extends ScreenAdapter {
    private final Game game;
    private ModelBatch batch;
    private Environment env;
    private PerspectiveCamera camera;
    private ModelBuilder builder;
    private final Array<ModelInstance> world = new Array<>();
    private final Array<Model> ownedModels = new Array<>();
    private final Array<Npc> people = new Array<>();
    private Model playerModel;
    private ModelInstance player;
    private Stage stage;
    private BitmapFont font;
    private Skin skin;
    private Label stats;
    private float px=0, pz=4, yaw=0, moveX=0, moveZ=0, time=0;
    private int istighfar=0, coins=120, level=1, energy=100, hunger=0, thirst=0, reputation=0, homes=0, jobLevel=0, reports=0, allies=0, weather=0;
    private float needsTimer=0;
    private String notice="مرحباً بك في مدينة المستغفرين";
    private final Preferences save=Gdx.app.getPreferences("city_istighfar_save");
    private static final float WORLD=34f;

    static class Npc {
        ModelInstance model; float angle, radius, speed;
        Npc(ModelInstance m,float a,float r,float s){model=m;angle=a;radius=r;speed=s;}
    }

    CityScreen(Game game){this.game=game;}

    @Override public void show() {
        batch=new ModelBatch(); builder=new ModelBuilder(); env=new Environment();
        env.set(new ColorAttribute(ColorAttribute.AmbientLight,0.78f,0.78f,0.78f,1));
        env.add(new DirectionalLight().set(0.95f,0.92f,0.84f,-0.5f,-1f,-0.25f));
        camera=new PerspectiveCamera(67,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        camera.near=0.1f; camera.far=120f;
        makeWorld();
        px=MathUtils.clamp(save.getFloat("playerX",0),-15,15); pz=MathUtils.clamp(save.getFloat("playerZ",4),-15,15); player.transform.setToTranslation(px,.92f,pz);
        istighfar=save.getInteger("dhikr",0); coins=save.getInteger("coins",120); level=save.getInteger("level",1); energy=save.getInteger("energy",100); hunger=save.getInteger("hunger",0); thirst=save.getInteger("thirst",0); reputation=save.getInteger("reputation",0); homes=save.getInteger("homes",0); jobLevel=save.getInteger("jobLevel",0); reports=save.getInteger("reports",0); allies=save.getInteger("allies",0); weather=save.getInteger("weather",0);
        setupHud();
        Gdx.input.setInputProcessor(new InputMultiplexer(stage,new InputAdapter(){
            @Override public boolean touchDown(int x,int y,int p,int b){ if(x<Gdx.graphics.getWidth()*0.42f){moveX=(x-Gdx.graphics.getWidth()*0.21f)/(Gdx.graphics.getWidth()*0.21f);moveZ=(y-Gdx.graphics.getHeight()*0.78f)/(Gdx.graphics.getHeight()*0.22f);return true;} return false;}
            @Override public boolean touchDragged(int x,int y,int p){if(x<Gdx.graphics.getWidth()*0.48f){moveX=MathUtils.clamp((x-Gdx.graphics.getWidth()*0.21f)/(Gdx.graphics.getWidth()*0.21f),-1,1);moveZ=MathUtils.clamp((y-Gdx.graphics.getHeight()*0.78f)/(Gdx.graphics.getHeight()*0.22f),-1,1);return true;}return false;}
            @Override public boolean touchUp(int x,int y,int p,int b){moveX=moveZ=0;return false;}
            @Override public boolean keyDown(int key){if(key==Input.Keys.ESCAPE||key==Input.Keys.BACK){Gdx.app.exit();return true;}return false;}
        }));
    }

    private Material mat(Color c){return new Material(ColorAttribute.createDiffuse(c),ColorAttribute.createSpecular(Color.WHITE),FloatAttribute.createShininess(24f));}
    private void addBox(float x,float y,float z,float w,float h,float d,Color c){
        Model m=builder.createBox(w,h,d,GL20.GL_TRIANGLES,mat(c),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        ownedModels.add(m);
        ModelInstance i=new ModelInstance(m); i.transform.setToTranslation(x,y,z); world.add(i);
    }
    private void addTree(float x,float z){
        Model trunk=builder.createCylinder(.35f,2.4f,.35f,8,GL20.GL_TRIANGLES,mat(new Color(.38f,.22f,.1f,1)),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        Model crown=builder.createSphere(1.9f,1.2f,1.9f,12,8,GL20.GL_TRIANGLES,mat(new Color(.12f,.42f,.19f,1)),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        ownedModels.add(trunk); ownedModels.add(crown);
        ModelInstance a=new ModelInstance(trunk);a.transform.setToTranslation(x,1.2f,z);world.add(a);
        ModelInstance b=new ModelInstance(crown);b.transform.setToTranslation(x,2.55f,z);world.add(b);
    }
    private void building(float x,float z,float w,float h,float d,Color c){
        addBox(x,h/2,z,w,h,d,c);
        addBox(x,h+.12f,z,w+.35f,.24f,d+.35f,new Color(.36f,.19f,.12f,1));
        addBox(x,h*.48f,z-d/2-.015f,w*.18f,h*.34f,.05f,new Color(.22f,.43f,.58f,1));
        addBox(x+w*.28f,h*.48f,z-d/2-.015f,w*.18f,h*.34f,.05f,new Color(.22f,.43f,.58f,1));
    }
    private void makeWorld(){
        addBox(0,-.18f,0,WORLD,.3f,WORLD,new Color(.76f,.69f,.52f,1));
        // road grid and central plaza
        for(int i=-15;i<=15;i+=10){addBox(i,.005f,0,2.5f,.035f,WORLD,new Color(.28f,.29f,.29f,1));addBox(0,.006f,i,WORLD,.035f,2.5f,new Color(.28f,.29f,.29f,1));}
        addBox(0,.02f,0,10,.08f,10,new Color(.83f,.78f,.63f,1));
        addBox(0,.28f,0,1.9f,.5f,1.9f,new Color(.22f,.58f,.72f,1));
        for(int i=-14;i<=14;i+=7){addTree(i,-14);addTree(i,14);addTree(-14,i);addTree(14,i);}
        Color sand=new Color(.79f,.63f,.42f,1), cream=new Color(.88f,.78f,.61f,1), white=new Color(.83f,.82f,.75f,1);
        building(-8,-8,5,5,5,sand);building(0,-9,5,7,5,cream);building(8,-8,5,4,5,white);
        building(-9,0,5,6,5,cream);building(9,0,5,6,5,sand);
        building(-8,9,5,4,5,white);building(0,9,6,5,5,sand);building(8,9,5,7,5,cream);
        Model pm=builder.createCapsule(.62f,1.75f,8,GL20.GL_TRIANGLES,mat(new Color(.12f,.22f,.32f,1)),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
        playerModel=pm;ownedModels.add(pm);player=new ModelInstance(pm);player.transform.setToTranslation(px,.9f,pz);
        for(int n=0;n<7;n++){
            Model npc=builder.createCapsule(.52f,1.6f,8,GL20.GL_TRIANGLES,mat(new Color(.48f,.24f,.16f,1)),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);
            ownedModels.add(npc);
            ModelInstance ni=new ModelInstance(npc);people.add(new Npc(ni,n*MathUtils.PI2/7,4.2f,.25f+(n%3)*.08f));
        }
    }
    private void setupHud(){
        stage=new Stage(new ScreenViewport());font=new BitmapFont();skin=new Skin();
        Pixmap p=new Pixmap(2,2,Pixmap.Format.RGBA8888);p.setColor(new Color(.08f,.16f,.18f,.92f));p.fill();Texture t=new Texture(p);p.dispose();
        TextButton.TextButtonStyle bs=new TextButton.TextButtonStyle();bs.up=new TextureRegionDrawable(new TextureRegion(t));bs.down=bs.up;bs.font=font;bs.fontColor=Color.WHITE;skin.add("default",bs);
        Label.LabelStyle ls=new Label.LabelStyle(font,Color.WHITE);skin.add("default",ls);
        Table root=new Table();root.setFillParent(true);root.top().left().pad(12);stage.addActor(root);
        stats=new Label("",skin);root.add(stats).left().expandX().row();
        Table actions=new Table();actions.bottom().right().pad(12);actions.setFillParent(true);stage.addActor(actions);
        addAction(actions,"استغفار",()->dhikr());addAction(actions,"العمل",()->work());addAction(actions,"السوق",()->market());addAction(actions,"بناء",()->build());addAction(actions,"مهام",()->mission());addAction(actions,"راحة",()->rest());addAction(actions,"مساعدة",()->helpNpc());addAction(actions,"وظيفة",()->job());addAction(actions,"عقار",()->property());addAction(actions,"بلاغ",()->reportIssue());addAction(actions,"تحالف",()->alliance());addAction(actions,"الطقس",()->changeWeather());
        Label hint=new Label("حرّك بإصبعك في يسار الشاشة • استكشف المدينة",skin);hint.setPosition(14,14);stage.addActor(hint);
    }
    private void addAction(Table t,String name,Runnable action){
        TextButton b=new TextButton(name,skin);b.addListener(new ClickListener(){@Override public void clicked(InputEvent e,float x,float y){action.run();}});t.add(b).width(105).height(48).pad(4);
        if(t.getChildren().size%2==0)t.row();
    }
    private void refresh(){stats.setText("مدينة المستغفرين | المستوى "+level+" | المال "+coins+" | الطاقة "+energy+"\nالجوع "+hunger+"% | العطش "+thirst+"% | السمعة "+reputation+"\nالممتلكات "+homes+" | الوظائف "+jobLevel+" | البلاغات "+reports+" | مبادرات السلام "+allies+" | الطقس "+weatherName()+"\nالاستغفار: "+istighfar+" | "+notice);}
    private void dhikr(){istighfar++;coins+=2;if(istighfar%25==0){level++;coins+=20;notice="أحسنت! ارتفع مستواك وحصلت على مكافأة.";}else notice="تقبّل الله منك. استمر على الذكر.";saveState();refresh();}
    private void work(){if(energy<10||hunger>85||thirst>85){notice="احتياجاتك لا تسمح بالعمل الآن. تناول الطعام واشرب الماء واسترح.";refresh();return;}energy-=10;hunger=Math.min(100,hunger+8);thirst=Math.min(100,thirst+12);coins+=35;saveState();notice="أنجزت عملاً يومياً وحصلت على 35 قطعة.";refresh();}
    private void market(){if(coins<50){notice="تحتاج إلى 50 قطعة لشراء مستلزمات.";refresh();return;}coins-=50;hunger=Math.max(0,hunger-45);thirst=Math.max(0,thirst-55);energy=Math.min(100,energy+10);saveState();notice="اشتريت طعاماً وماءً. تحسنت احتياجاتك.";refresh();}
    private void build(){if(coins<100){notice="البناء يحتاج 100 قطعة.";refresh();return;}if(homes>=8){notice="وصلت إلى الحد الحالي للبناء في هذه المنطقة.";refresh();return;}coins-=100;homes++;addBox(px+3,.7f,pz-3,2,1.4f,2,new Color(.7f,.48f,.29f,1));saveState();notice="بنيت منشأة جديدة في حيك. عدد منشآتك: "+homes;refresh();}
    private void mission(){if(reputation>=5){notice="أنجزت مهام اليوم بالفعل. عد لاحقاً.";refresh();return;}reputation++;coins+=25;saveState();notice="مهمة مكتملة لخدمة المدينة: +25 قطعة وسمعة.";refresh();}
    private void rest(){energy=Math.min(100,energy+35);saveState();notice="استرحت واستعدت 35 من الطاقة.";refresh();}
    private void helpNpc(){Npc nearest=null;float best=4f;for(Npc n:people){Vector3 p=new Vector3();n.model.transform.getTranslation(p);float d=Vector2.dst(px,pz,p.x,p.z);if(d<best){best=d;nearest=n;}}if(nearest==null){notice="اقترب من أحد السكان أولاً لمساعدته.";refresh();return;}reputation++;coins+=10;saveState();notice="ساعدت أحد السكان: +10 قطع وسمعة.";refresh();}
    private void job(){if(energy<15||hunger>80||thirst>80){notice="اعتنِ باحتياجاتك قبل العمل.";refresh();return;}jobLevel++;int wage=45+jobLevel*5;coins+=wage;energy-=15;hunger=Math.min(100,hunger+6);thirst=Math.min(100,thirst+8);saveState();notice="أنجزت دوامك. أجرك "+wage+" قطعة.";refresh();}
    private void property(){int price=180+homes*60;if(coins<price){notice="شراء العقار التالي يحتاج "+price+" قطعة.";refresh();return;}coins-=price;homes++;addBox(px-3,.65f,pz-4,2.4f,1.3f,2.4f,new Color(.72f,.56f,.34f,1));saveState();notice="اشتريت عقاراً جديداً. عدد ممتلكاتك "+homes;refresh();}
    private void reportIssue(){reports++;reputation+=2;saveState();notice="سُجل بلاغ مدني للبلدية ضمن مهام المدينة.";refresh();}
    private void alliance(){if(coins<30){notice="تحتاج 30 قطعة لتنظيم مبادرة تعاون.";refresh();return;}coins-=30;allies++;reputation+=2;saveState();notice="أنشأت مبادرة تعاون وسلام مع سكان الحي.";refresh();}
    private String weatherName(){return weather==0?"صحو":weather==1?"غائم":"ممطر";}
    private void changeWeather(){weather=(weather+1)%3;saveState();notice="تغير الطقس إلى: "+weatherName();refresh();}
    private void saveState(){save.putInteger("dhikr",istighfar);save.putInteger("coins",coins);save.putInteger("level",level);save.putInteger("energy",energy);save.putInteger("hunger",hunger);save.putInteger("thirst",thirst);save.putInteger("reputation",reputation);save.putInteger("homes",homes);save.putInteger("jobLevel",jobLevel);save.putInteger("reports",reports);save.putInteger("allies",allies);save.putInteger("weather",weather);save.putFloat("playerX",px);save.putFloat("playerZ",pz);save.flush();}
    @Override public void render(float delta){
        time+=Math.min(delta,.05f);needsTimer+=delta;if(needsTimer>=25f){needsTimer=0;hunger=Math.min(100,hunger+1);thirst=Math.min(100,thirst+2);if(thirst>=100||hunger>=100)energy=Math.max(0,energy-2);saveState();}
        float speed=5f*delta;px+=moveX*speed;pz+=moveZ*speed;px=MathUtils.clamp(px,-15,15);pz=MathUtils.clamp(pz,-15,15);
        player.transform.setToTranslation(px,.92f,pz);
        for(Npc n:people){n.angle+=delta*n.speed;float x=MathUtils.cos(n.angle)*n.radius,z=MathUtils.sin(n.angle)*n.radius;n.model.transform.setToTranslation(x,.82f,z);}
        camera.position.set(px+10,13,pz+13);camera.lookAt(px,0,pz);camera.up.set(Vector3.Y);camera.update();
        Gdx.gl.glViewport(0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());if(weather==0)Gdx.gl.glClearColor(.49f,.69f,.82f,1);else if(weather==1)Gdx.gl.glClearColor(.40f,.48f,.56f,1);else Gdx.gl.glClearColor(.30f,.39f,.48f,1);Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT|GL20.GL_DEPTH_BUFFER_BIT);Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        batch.begin(camera);for(ModelInstance i:world)batch.render(i,env);for(Npc n:people)batch.render(n.model,env);batch.render(player,env);batch.end();
        refresh();stage.act(delta);stage.draw();
    }
    @Override public void pause(){saveState();}\n    @Override public void hide(){saveState();}\n    @Override public void resize(int w,int h){if(stage!=null)stage.getViewport().update(w,h,true);if(camera!=null){camera.viewportWidth=w;camera.viewportHeight=h;camera.update();}}
    @Override public void dispose(){if(batch!=null)batch.dispose();for(Model m:ownedModels)m.dispose();if(stage!=null)stage.dispose();if(skin!=null)skin.dispose();if(font!=null)font.dispose();}
}
