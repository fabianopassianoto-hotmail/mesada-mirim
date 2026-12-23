package br.com.mesadamirim;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private MesadaDb db;
    private LinearLayout page;
    private LinearLayout root;
    private LinearLayout shell;
    private static final int NAVY=Color.rgb(35,37,91), BLUE=Color.rgb(66,91,214), PURPLE=Color.rgb(115,71,220), PALE=Color.rgb(246,244,255), GREEN=Color.rgb(42,174,140), ORANGE=Color.rgb(244,160,62), GOLD=Color.rgb(255,205,91), INK=Color.rgb(48,50,99), MUTED=Color.rgb(112,112,150), WHITE=Color.WHITE;
    private static final String[] DAYS={"Segunda-feira","Terça-feira","Quarta-feira","Quinta-feira","Sexta-feira","Sábado","Domingo"};

    @Override public void onCreate(Bundle state) { super.onCreate(state); getWindow().setStatusBarColor(NAVY); getWindow().setNavigationBarColor(NAVY); db=new MesadaDb(this); if(db.configured()) db.ensureCycles(LocalDate.now()); showHome(); }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView text(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,Typeface.BOLD);return v;}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable gradient(int first,int second,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{first,second});d.setCornerRadius(dp(radius));return d;}
    private void startPage(String title){
        root=column();root.setGravity(Gravity.CENTER_HORIZONTAL);root.setBackgroundColor(PALE);shell=column();shell.setBackgroundColor(PALE);int screenWidth=getResources().getDisplayMetrics().widthPixels;int shellWidth=Math.min(screenWidth-dp(24),dp(560));root.addView(shell,new LinearLayout.LayoutParams(shellWidth,-1));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(16),dp(9),dp(10),dp(9));header.setBackground(gradient(BLUE,PURPLE,22));
        LinearLayout brand=column();TextView brandTitle=text("PEQUENO UNIVERSO",14,WHITE,true);TextView brandSub=text("um mundo de conquistas",11,Color.rgb(235,232,255),false);brand.addView(brandTitle);brand.addView(brandSub);header.addView(text("🪐",28,WHITE,true),new LinearLayout.LayoutParams(dp(42),dp(42)));header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView more=text("⋮",27,WHITE,true);more.setGravity(Gravity.CENTER);more.setBackground(shape(Color.rgb(95,82,196),40));header.addView(more,new LinearLayout.LayoutParams(dp(42),dp(42)));more.setContentDescription("Abrir menu");more.setOnClickListener(v->{PopupMenu menu=new PopupMenu(this,more);menu.getMenu().add("Minhas tarefas").setOnMenuItemClickListener(item->{showTasks();return true;});menu.getMenu().add("Configurações do responsável").setOnMenuItemClickListener(item->{showSettings();return true;});menu.getMenu().add("Sobre").setOnMenuItemClickListener(item->{showAbout();return true;});menu.show();});
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.setMargins(dp(12),dp(8),dp(12),dp(4));shell.addView(header,hp);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);page=column();page.setPadding(dp(16),dp(14),dp(16),dp(18));scroll.addView(page);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
        TextView heading=text(title,25,INK,true);heading.setPadding(dp(2),dp(1),0,dp(12));page.addView(heading);
    }
    private void addButton(String label,int color,Runnable action){TextView b=text(label,16,WHITE,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(16),0,dp(16),0);b.setBackground(gradient(color,color==BLUE?PURPLE:color,19));b.setClickable(true);b.setFocusable(true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.bottomMargin=dp(9);page.addView(b,p);b.setOnClickListener(v->action.run());}
    private void showStyledDialog(AlertDialog dialog){dialog.setOnShowListener(v->{if(dialog.getButton(AlertDialog.BUTTON_POSITIVE)!=null)dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(PURPLE);if(dialog.getButton(AlertDialog.BUTTON_NEGATIVE)!=null)dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(MUTED);});dialog.show();}
    private void addLabel(String s){TextView v=text(s,18,INK,true);v.setPadding(dp(2),dp(10),dp(2),dp(7));page.addView(v);}
    private void addCard(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);v.setBackground(shape(WHITE,21));v.setPadding(dp(15),dp(14),dp(15),dp(14));page.addView(v,p);}
    private TextView line(String s){TextView v=text(s,16,INK,false);v.setLineSpacing(dp(3),1f);v.setPadding(0,dp(3),0,dp(3));return v;}
    private String prettyDate(LocalDate date){String value=date.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM",new Locale("pt","BR")));return Character.toUpperCase(value.charAt(0))+value.substring(1);}
    private void addDayHeader(LocalDate date){TextView day=text("📅   Tarefas de "+prettyDate(date),14,INK,true);day.setPadding(dp(13),dp(12),dp(13),dp(12));day.setBackground(shape(Color.rgb(233,229,255),16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);page.addView(day,p);}
    private void addBalanceCard(long earned,long cap,String endDate){LinearLayout card=column();TextView label=text("TESOURO DESTE CICLO",11,MUTED,true);card.addView(label);LinearLayout amounts=new LinearLayout(this);amounts.setGravity(Gravity.CENTER_VERTICAL);TextView total=text(MesadaDb.money(earned),28,INK,true);amounts.addView(total);TextView capText=text("  /  "+MesadaDb.money(cap),14,MUTED,true);amounts.addView(capText);card.addView(amounts);float progress=cap<=0?0:Math.min(1f,(float)earned/(float)cap);LinearLayout track=new LinearLayout(this);track.setOrientation(LinearLayout.HORIZONTAL);track.setClipToOutline(true);track.setBackground(shape(Color.rgb(232,230,245),20));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,dp(11));tp.topMargin=dp(8);tp.bottomMargin=dp(8);card.addView(track,tp);View fill=new View(this);fill.setBackground(gradient(GOLD,GREEN,20));track.addView(fill,new LinearLayout.LayoutParams(0,-1,Math.max(progress,earned>0?0.035f:0f)));View rest=new View(this);rest.setBackgroundColor(Color.TRANSPARENT);track.addView(rest,new LinearLayout.LayoutParams(0,-1,Math.max(.001f,1f-progress)));LinearLayout foot=new LinearLayout(this);foot.setGravity(Gravity.CENTER_VERTICAL);TextView earnedLabel=text("🌟 Você já conquistou",12,MUTED,false);foot.addView(earnedLabel,new LinearLayout.LayoutParams(0,-2,1));foot.addView(text("Até "+endDate,12,PURPLE,true));card.addView(foot);addCard(card);}

    private void showHome(){
        if(!db.configured()){showSetup();return;} db.ensureCycles(LocalDate.now()); String child=db.nickname().trim(); startPage(child.isEmpty()?"Olá, vamos cuidar das tarefas!":"Olá, "+child+"!");
        String[] dates=db.currentDates(); LocalDate end=LocalDate.parse(dates[1]);
        addDayHeader(LocalDate.now());
        addBalanceCard(db.earned(),db.cap(),end.format(DateTimeFormatter.ofPattern("dd/MM")));
        List<MesadaDb.Occurrence> items=db.today();long done=items.stream().filter(o->o.done).count();
        LinearLayout section=new LinearLayout(this);section.setGravity(Gravity.CENTER_VERTICAL);TextView sectionTitle=text("Plano de hoje",19,INK,true);section.addView(sectionTitle,new LinearLayout.LayoutParams(0,-2,1));TextView count=text(done+" de "+items.size()+" feitas",11,PURPLE,true);count.setPadding(dp(10),dp(7),dp(10),dp(7));count.setBackground(shape(Color.rgb(235,231,255),30));section.addView(count);page.addView(section);addSpace(9);
        if(items.isEmpty()){LinearLayout empty=column();empty.setGravity(Gravity.CENTER);TextView planet=text("🪐",43,INK,true);planet.setGravity(Gravity.CENTER);empty.addView(planet);TextView noTasks=text("Hoje está livre!\nAproveite para brincar e descansar.",16,INK,true);noTasks.setGravity(Gravity.CENTER);noTasks.setPadding(0,dp(8),0,0);empty.addView(noTasks);addCard(empty);}
        for(MesadaDb.Occurrence o:items){
            LinearLayout card=column();LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);TextView icon=text(o.emoji,23,INK,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(o.done?Color.rgb(222,247,239):Color.rgb(235,232,255),15));row.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));LinearLayout copy=column();copy.setPadding(dp(11),0,dp(5),0);copy.addView(text(o.name,15,INK,true));copy.addView(text(MesadaDb.money(o.cents),12,MUTED,false));row.addView(copy,new LinearLayout.LayoutParams(0,-2,1));TextView amount=text(o.done?"✓":"+",18,o.done?GREEN:PURPLE,true);amount.setGravity(Gravity.CENTER);amount.setBackground(shape(o.done?Color.rgb(223,247,239):Color.rgb(238,233,255),35));row.addView(amount,new LinearLayout.LayoutParams(dp(37),dp(37)));card.addView(row);
            TextView action=text(o.done?"🌟  Feita! (toque para desfazer)":"Marque quando terminar  →",13,o.done?GREEN:PURPLE,true);action.setGravity(Gravity.CENTER);action.setBackground(shape(o.done?Color.rgb(230,248,241):Color.rgb(240,237,255),14));action.setPadding(dp(10),dp(11),dp(10),dp(11));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=dp(12);card.addView(action,ap);addCard(card);card.setOnClickListener(v->{db.mark(o.id,!o.done);showHome();});action.setOnClickListener(v->{db.mark(o.id,!o.done);showHome();});
        }
        addHomeBottomNav();
    }

    private void showSetup(){startPage("Vamos começar!");addCard(line("🌠  O responsável prepara o seu primeiro ciclo e escolhe as tarefas. Depois, é só marcar cada missão quando você terminar."));addButton("🚀   Preparar meu universo",BLUE,this::settingsDialog);}
    private void showSettings(){startPage("Configurações");addCard(line("💰  Limite do ciclo: "+MesadaDb.money(db.cap())+"\n\n🗓️  Ciclo: "+(db.cycleType().equals("WEEKLY")?"Semanal":"Mensal")));addButton("✏️   Editar limite e ciclo",BLUE,this::settingsDialog);addButton("←   Voltar para hoje",NAVY,this::showHome);}
    private void showAbout(){startPage("Sobre o app");LinearLayout about=column();about.setGravity(Gravity.CENTER);TextView logo=text("🪐",58,INK,true);logo.setGravity(Gravity.CENTER);about.addView(logo);TextView name=text("Mesada Mirim",23,INK,true);name.setGravity(Gravity.CENTER);name.setPadding(0,dp(8),0,dp(8));about.addView(name);TextView desc=text("Um universo de pequenas conquistas e educação financeira.",14,MUTED,false);desc.setGravity(Gravity.CENTER);about.addView(desc);addSpace(16);addCard(about);addCard(line("📦  Versão do APK\n     "+BuildConfig.VERSION_NAME+" ("+BuildConfig.VERSION_CODE+")"));addCard(line("✍️  Autor\n     Fabiano Passianoto"));addButton("←   Voltar",PURPLE,this::showHome);}
    private void addSpace(int height){View spacer=new View(this);page.addView(spacer,new LinearLayout.LayoutParams(1,dp(height)));}
    private void addHomeBottomNav(){LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setBackground(shape(WHITE,19));LinearLayout today=navItem("🌍","Hoje",true);LinearLayout diary=navItem("📖","Meu diário",false);nav.addView(today,new LinearLayout.LayoutParams(0,dp(60),1));nav.addView(diary,new LinearLayout.LayoutParams(0,dp(60),1));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(64));p.setMargins(dp(12),dp(2),dp(12),dp(10));shell.addView(nav,p);today.setOnClickListener(v->showHome());diary.setOnClickListener(v->showHistory());}
    private LinearLayout navItem(String icon,String label,boolean selected){LinearLayout group=column();group.setGravity(Gravity.CENTER);TextView glyph=text(icon,19,selected?PURPLE:MUTED,true);glyph.setGravity(Gravity.CENTER);TextView caption=text(label,11,selected?PURPLE:MUTED,selected);caption.setGravity(Gravity.CENTER);group.addView(glyph);group.addView(caption);return group;}
    private void settingsDialog(){
        LinearLayout form=column();form.setPadding(dp(18),dp(10),dp(18),dp(4));EditText name=field("Apelido da criança (opcional)",false);name.setText(db.nickname());form.addView(name);
        EditText cap=field("Teto do ciclo em reais (ex.: 20,00)",false);if(db.configured())cap.setText(String.format(java.util.Locale.forLanguageTag("pt-BR"),"%.2f",db.cap()/100.0));form.addView(cap);
        Spinner cycle=spinner(new String[]{"Semanal","Mensal"});cycle.setSelection(db.cycleType().equals("MONTHLY")?1:0);form.addView(cycle);
        Spinner week=spinner(DAYS);week.setSelection(Math.max(0,db.weekStart()-1));form.addView(week);TextView hint=text("O dia de início só se aplica ao ciclo semanal.",13,Color.DKGRAY,false);form.addView(hint);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Configurar a mesada").setView(form).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->{
            try{long cents=parseMoney(cap.getText().toString());if(cents<=0)throw new IllegalArgumentException("Digite um teto maior que zero.");if(db.configured()&&db.currentDates()!=null&&db.allocated()>cents)throw new IllegalArgumentException("O limite não pode ficar abaixo do valor já reservado para este ciclo ("+MesadaDb.money(db.allocated())+").");db.saveSettings(name.getText().toString().trim(),cents,cycle.getSelectedItemPosition()==0?"WEEKLY":"MONTHLY",week.getSelectedItemPosition()+1);db.ensureCycles(LocalDate.now());showHome();}catch(Exception e){toast(e.getMessage());settingsDialog();}
        }).create();showStyledDialog(dialog);
    }

    private void showTasks(){startPage("Minhas missões");addCard(line("Cada missão tem um valor e uma frequência. O total configurado fica dentro do teto de "+MesadaDb.money(db.cap())+" por ciclo."));addButton("＋   Criar uma missão",BLUE,()->taskDialog(null));for(MesadaDb.Task t:db.tasks(true)){LinearLayout card=column();LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);TextView icon=text(t.emoji,24,INK,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(Color.rgb(235,232,255),15));row.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));LinearLayout copy=column();copy.setPadding(dp(11),0,0,0);copy.addView(text(t.name,16,INK,true));copy.addView(text(MesadaDb.money(t.cents)+"  •  "+t.cadenceLabel(),12,MUTED,false));row.addView(copy);card.addView(row);LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);TextView edit=text("✏️  Editar",13,PURPLE,true);edit.setGravity(Gravity.CENTER);edit.setBackground(shape(Color.rgb(239,235,255),14));TextView remove=text("Desativar",13,MUTED,true);remove.setGravity(Gravity.CENTER);remove.setBackground(shape(Color.rgb(243,242,248),14));LinearLayout.LayoutParams buttonP=new LinearLayout.LayoutParams(0,dp(43),1);buttonP.setMargins(0,dp(12),dp(5),0);actions.addView(edit,buttonP);LinearLayout.LayoutParams removeP=new LinearLayout.LayoutParams(0,dp(43),1);removeP.setMargins(dp(5),dp(12),0,0);actions.addView(remove,removeP);card.addView(actions);addCard(card);edit.setOnClickListener(v->taskDialog(t));remove.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Desativar esta missão? As marcações já feitas serão mantidas.").setNegativeButton("Cancelar",null).setPositiveButton("Desativar",(a,b)->{db.deactivateTask(t.id,LocalDate.now());showTasks();}).show());}addButton("←   Voltar para hoje",NAVY,this::showHome);}

    private void taskDialog(MesadaDb.Task existing){
        LinearLayout form=column();form.setPadding(dp(18),dp(8),dp(18),dp(4));EditText name=field("Nome da tarefa",false);if(existing!=null)name.setText(existing.name);form.addView(name);
        Spinner emoji=spinner(new String[]{"🧹","📚","🪥","🧸","🐶","🌱","🍽️","⭐"});if(existing!=null){String[] es={"🧹","📚","🪥","🧸","🐶","🌱","🍽️","⭐"};for(int i=0;i<es.length;i++)if(es[i].equals(existing.emoji))emoji.setSelection(i);}form.addView(emoji);
        EditText amount=field("Valor em reais (ex.: 3,00)",false);if(existing!=null)amount.setText(String.format(java.util.Locale.forLanguageTag("pt-BR"),"%.2f",existing.cents/100.0));form.addView(amount);
        Spinner cadence=spinner(new String[]{"Todos os dias","Dias da semana selecionados","Uma vez (escolher data)","Semanal em um dia"});if(existing!=null){int i=existing.schedule.equals("DAILY")?0:existing.schedule.equals("WEEKDAYS")?1:existing.schedule.equals("ONCE")?2:3;cadence.setSelection(i);}form.addView(cadence);
        Spinner day=spinner(DAYS);if(existing!=null&&existing.schedule.equals("WEEKLY"))day.setSelection(Math.max(0,existing.day-1));form.addView(day);
        EditText onceDate=field("Data da tarefa (dd/mm/aaaa)",false);onceDate.setFocusable(false);onceDate.setClickable(true);LocalDate initialOnce=existing!=null&&existing.schedule.equals("ONCE")?LocalDate.ofEpochDay(existing.day):LocalDate.now();onceDate.setText(initialOnce.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));onceDate.setOnClickListener(v->new DatePickerDialog(this,(picker,year,month,dayOfMonth)->onceDate.setText(LocalDate.of(year,month+1,dayOfMonth).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),initialOnce.getYear(),initialOnce.getMonthValue()-1,initialOnce.getDayOfMonth()).show());form.addView(onceDate);
        CheckBox[] weekdays=new CheckBox[7];LinearLayout checks=column();for(int i=0;i<7;i++){weekdays[i]=new CheckBox(this);weekdays[i].setText(DAYS[i]);weekdays[i].setTextColor(INK);weekdays[i].setButtonTintList(android.content.res.ColorStateList.valueOf(PURPLE));weekdays[i].setChecked(existing!=null&&existing.schedule.equals("WEEKDAYS")&&(existing.day&(1<<i))!=0);checks.addView(weekdays[i]);}form.addView(checks);
        cadence.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?>p){}public void onItemSelected(android.widget.AdapterView<?>p,View v,int pos,long id){checks.setVisibility(pos==1?View.VISIBLE:View.GONE);day.setVisibility(pos==3?View.VISIBLE:View.GONE);onceDate.setVisibility(pos==2?View.VISIBLE:View.GONE);}});
        AlertDialog taskDialog=new AlertDialog.Builder(this).setTitle(existing==null?"Nova missão":"Editar missão").setView(form).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(dialog,which)->{
            try{String taskName=name.getText().toString().trim();if(taskName.isEmpty())throw new IllegalArgumentException("Dê um nome para a tarefa.");long cents=parseMoney(amount.getText().toString());if(cents<=0)throw new IllegalArgumentException("O valor precisa ser maior que zero.");int selected=cadence.getSelectedItemPosition();String schedule=selected==0?"DAILY":selected==1?"WEEKDAYS":selected==2?"ONCE":"WEEKLY";int value=selected==1?0:selected==2?(int)LocalDate.parse(onceDate.getText().toString(),DateTimeFormatter.ofPattern("dd/MM/yyyy")).toEpochDay():selected==3?day.getSelectedItemPosition()+1:0;if(selected==1){for(int i=0;i<7;i++)if(weekdays[i].isChecked())value|=(1<<i);if(value==0)throw new IllegalArgumentException("Escolha pelo menos um dia.");}if(selected==2){LocalDate oneOff=LocalDate.ofEpochDay(value);LocalDate cycleEnd=LocalDate.parse(db.currentDates()[1]);if(oneOff.isBefore(LocalDate.now())||oneOff.isAfter(cycleEnd))throw new IllegalArgumentException("Escolha uma data entre hoje e o fim do ciclo.");}
                MesadaDb.Task t=new MesadaDb.Task(existing==null?0:existing.id,taskName,emoji.getSelectedItem().toString(),cents,schedule,value,true);long max=db.prospectiveMaximum(t,existing==null?0:existing.id);if(max>db.cap())throw new IllegalArgumentException("Essa tarefa faria o máximo do ciclo chegar a "+MesadaDb.money(max)+", acima do teto de "+MesadaDb.money(db.cap())+".");db.saveTask(t,LocalDate.now(),LocalDate.parse(db.currentDates()[1]));showTasks();
            }catch(Exception e){toast(e.getMessage());taskDialog(existing);}
        }).create();showStyledDialog(taskDialog);
    }

    private void showHistory(){startPage("Diário da mesada");List<String> rows=db.history();List<Long> ids=db.historyIds();if(rows.isEmpty()){LinearLayout empty=column();empty.setGravity(Gravity.CENTER);TextView star=text("🌟",42,INK,true);star.setGravity(Gravity.CENTER);empty.addView(star);TextView message=text("Suas semanas e meses\nconquistados vão aparecer aqui.",15,INK,true);message.setGravity(Gravity.CENTER);message.setPadding(0,dp(8),0,0);empty.addView(message);addCard(empty);}for(int i=0;i<rows.size();i++){final long id=ids.get(i);LinearLayout card=column();card.addView(line("📘  "+rows.get(i)));TextView toggle=text(rows.get(i).contains("Pago")?"✓   Pago  •  tocar para mudar":"○   Pendente  •  tocar para marcar pago",13,rows.get(i).contains("Pago")?GREEN:PURPLE,true);toggle.setGravity(Gravity.CENTER);toggle.setPadding(dp(8),dp(11),dp(8),dp(11));toggle.setBackground(shape(rows.get(i).contains("Pago")?Color.rgb(224,247,239):Color.rgb(239,235,255),14));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(9);card.addView(toggle,tp);addCard(card);toggle.setOnClickListener(v->{db.setPaid(id,!rows.get((int)ids.indexOf(id)).contains("Pago"));showHistory();});}addButton("←   Voltar para hoje",NAVY,this::showHome);}

    private EditText field(String hint,boolean multiline){EditText e=new EditText(this);e.setHint(hint);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setSingleLine(!multiline);e.setTextSize(15);e.setPadding(dp(13),dp(7),dp(13),dp(7));e.setBackground(shape(Color.rgb(246,245,251),15));e.setMinHeight(dp(48));if(hint.contains("reais"))e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(8);e.setLayoutParams(p);return e;}
    private Spinner spinner(String[] values){Spinner s=new Spinner(this);s.setPadding(dp(9),dp(4),dp(9),dp(4));s.setBackground(shape(Color.rgb(246,245,251),15));s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.bottomMargin=dp(8);s.setLayoutParams(p);return s;}
    private long parseMoney(String raw){String v=raw.trim().replace("R$","").replace(" ","").replace(".","").replace(',', '.');return Math.round(Double.parseDouble(v)*100);}
    private void toast(String message){Toast.makeText(this,message==null?"Não foi possível salvar. Confira os dados.":message,Toast.LENGTH_LONG).show();}
}
