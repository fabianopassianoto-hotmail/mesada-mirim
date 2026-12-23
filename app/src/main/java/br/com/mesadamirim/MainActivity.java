package br.com.mesadamirim;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private MesadaDb db;
    private LinearLayout page;
    private static final int NAVY=Color.rgb(38,52,91), BLUE=Color.rgb(61,118,219), PALE=Color.rgb(242,247,255), GREEN=Color.rgb(30,150,102), ORANGE=Color.rgb(235,142,51);
    private static final String[] DAYS={"Segunda-feira","Terça-feira","Quarta-feira","Quinta-feira","Sexta-feira","Sábado","Domingo"};

    @Override public void onCreate(Bundle state) { super.onCreate(state); getWindow().setStatusBarColor(NAVY); getWindow().setNavigationBarColor(NAVY); db=new MesadaDb(this); if(db.configured()) db.ensureCycles(LocalDate.now()); showHome(); }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView text(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,Typeface.BOLD);return v;}
    private void startPage(String title){LinearLayout outer=column();outer.setBackgroundColor(PALE);TextView bar=text("  🌟  MESADA MIRIM",18,Color.WHITE,true);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setBackgroundColor(NAVY);bar.setPadding(dp(10),dp(12),dp(10),dp(12));outer.addView(bar,new LinearLayout.LayoutParams(-1,dp(58)));ScrollView scroll=new ScrollView(this);page=column();page.setPadding(dp(18),dp(18),dp(18),dp(26));scroll.addView(page);outer.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(outer);TextView heading=text(title,25,NAVY,true);heading.setPadding(0,0,0,dp(14));page.addView(heading);}
    private void addButton(String label,int color,Runnable action){Button b=new Button(this);b.setText(label);b.setTextSize(16);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.bottomMargin=dp(9);page.addView(b,p);b.setOnClickListener(v->action.run());}
    private void addLabel(String s){TextView v=text(s,16,NAVY,false);v.setPadding(dp(2),dp(8),dp(2),dp(5));page.addView(v);}
    private void addCard(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);v.setBackgroundTintList(null);v.setBackgroundColor(Color.WHITE);v.setPadding(dp(14),dp(12),dp(14),dp(12));page.addView(v,p);}
    private TextView line(String s){TextView v=text(s,17,NAVY,false);v.setPadding(0,dp(4),0,dp(4));return v;}

    private void showHome(){
        if(!db.configured()){showSetup();return;} db.ensureCycles(LocalDate.now()); String child=db.nickname().trim(); startPage(child.isEmpty()?"Olá, vamos cuidar das tarefas!":"Olá, "+child+"!");
        String[] dates=db.currentDates(); LocalDate end=LocalDate.parse(dates[1]);
        addCard(line("📅  Até "+end.format(DateTimeFormatter.ofPattern("dd/MM"))+"\n💰  Feito: "+MesadaDb.money(db.earned())+" de "+MesadaDb.money(db.cap())+"\n✨  Ainda disponível: "+MesadaDb.money(Math.max(0,db.cap()-db.allocated()))));
        addLabel("Tarefas de hoje"); List<MesadaDb.Occurrence> items=db.today();
        if(items.isEmpty()) addCard(line("🎈  Hoje não tem tarefa programada. Aproveite o dia!"));
        for(MesadaDb.Occurrence o:items){LinearLayout card=column();TextView item=line(o.emoji+"  "+o.name+"\n     "+MesadaDb.money(o.cents)+(o.done?"  •  Feita ✓":""));card.addView(item);Button b=new Button(this);b.setText(o.done?"Desfazer":"Marcar como feita");b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(o.done?ORANGE:GREEN));card.addView(b);addCard(card);b.setOnClickListener(v->{db.mark(o.id,!o.done);showHome();});}
        addButton("🧩  Minhas tarefas",BLUE,this::showTasks);
        addButton("👨‍👩‍👧  Configurações do responsável",NAVY,this::showSettings);
        addButton("📚  Histórico da mesada",ORANGE,this::showHistory);
    }

    private void showSetup(){startPage("Vamos preparar a mesada!");addCard(line("O responsável configura o limite e o ciclo. Depois, você marca as tarefas feitas."));addButton("Começar configuração",BLUE,this::settingsDialog);}
    private void showSettings(){startPage("Configurações");addCard(line("Limite atual: "+MesadaDb.money(db.cap())+"\nCiclo: "+(db.cycleType().equals("WEEKLY")?"Semanal":"Mensal")));addButton("Editar limite e ciclo",BLUE,this::settingsDialog);addButton("Voltar",NAVY,this::showHome);}
    private void settingsDialog(){
        LinearLayout form=column();form.setPadding(dp(18),dp(10),dp(18),dp(4));EditText name=field("Apelido da criança (opcional)",false);name.setText(db.nickname());form.addView(name);
        EditText cap=field("Teto do ciclo em reais (ex.: 20,00)",false);if(db.configured())cap.setText(String.format(java.util.Locale.forLanguageTag("pt-BR"),"%.2f",db.cap()/100.0));form.addView(cap);
        Spinner cycle=spinner(new String[]{"Semanal","Mensal"});cycle.setSelection(db.cycleType().equals("MONTHLY")?1:0);form.addView(cycle);
        Spinner week=spinner(DAYS);week.setSelection(Math.max(0,db.weekStart()-1));form.addView(week);TextView hint=text("O dia de início só se aplica ao ciclo semanal.",13,Color.DKGRAY,false);form.addView(hint);
        new AlertDialog.Builder(this).setTitle("Configurar a mesada").setView(form).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->{
            try{long cents=parseMoney(cap.getText().toString());if(cents<=0)throw new IllegalArgumentException("Digite um teto maior que zero.");if(db.configured()&&db.currentDates()!=null&&db.allocated()>cents)throw new IllegalArgumentException("O limite não pode ficar abaixo do valor já reservado para este ciclo ("+MesadaDb.money(db.allocated())+").");db.saveSettings(name.getText().toString().trim(),cents,cycle.getSelectedItemPosition()==0?"WEEKLY":"MONTHLY",week.getSelectedItemPosition()+1);db.ensureCycles(LocalDate.now());showHome();}catch(Exception e){toast(e.getMessage());settingsDialog();}
        }).show();
    }

    private void showTasks(){startPage("Minhas tarefas");addCard(line("Os valores configurados respeitam o limite de "+MesadaDb.money(db.cap())+" por ciclo."));addButton("➕  Adicionar tarefa",BLUE,()->taskDialog(null));for(MesadaDb.Task t:db.tasks(true)){LinearLayout card=column();card.addView(line(t.emoji+"  "+t.name+"\n     "+MesadaDb.money(t.cents)+"  •  "+t.cadenceLabel()));LinearLayout row=new LinearLayout(this);Button edit=new Button(this);edit.setText("Editar");edit.setAllCaps(false);row.addView(edit,new LinearLayout.LayoutParams(0,dp(50),1));Button remove=new Button(this);remove.setText("Desativar");remove.setAllCaps(false);row.addView(remove,new LinearLayout.LayoutParams(0,dp(50),1));card.addView(row);addCard(card);edit.setOnClickListener(v->taskDialog(t));remove.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Desativar esta tarefa? As marcações já feitas serão mantidas.").setNegativeButton("Cancelar",null).setPositiveButton("Desativar",(a,b)->{db.deactivateTask(t.id,LocalDate.now());showTasks();}).show());}addButton("Voltar",NAVY,this::showHome);}

    private void taskDialog(MesadaDb.Task existing){
        LinearLayout form=column();form.setPadding(dp(18),dp(8),dp(18),dp(4));EditText name=field("Nome da tarefa",false);if(existing!=null)name.setText(existing.name);form.addView(name);
        Spinner emoji=spinner(new String[]{"🧹","📚","🪥","🧸","🐶","🌱","🍽️","⭐"});if(existing!=null){String[] es={"🧹","📚","🪥","🧸","🐶","🌱","🍽️","⭐"};for(int i=0;i<es.length;i++)if(es[i].equals(existing.emoji))emoji.setSelection(i);}form.addView(emoji);
        EditText amount=field("Valor em reais (ex.: 3,00)",false);if(existing!=null)amount.setText(String.format(java.util.Locale.forLanguageTag("pt-BR"),"%.2f",existing.cents/100.0));form.addView(amount);
        Spinner cadence=spinner(new String[]{"Todos os dias","Dias da semana selecionados","Uma vez (escolher data)","Semanal em um dia"});if(existing!=null){int i=existing.schedule.equals("DAILY")?0:existing.schedule.equals("WEEKDAYS")?1:existing.schedule.equals("ONCE")?2:3;cadence.setSelection(i);}form.addView(cadence);
        Spinner day=spinner(DAYS);if(existing!=null&&existing.schedule.equals("WEEKLY"))day.setSelection(Math.max(0,existing.day-1));form.addView(day);
        EditText onceDate=field("Data da tarefa (dd/mm/aaaa)",false);onceDate.setFocusable(false);onceDate.setClickable(true);LocalDate initialOnce=existing!=null&&existing.schedule.equals("ONCE")?LocalDate.ofEpochDay(existing.day):LocalDate.now();onceDate.setText(initialOnce.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));onceDate.setOnClickListener(v->new DatePickerDialog(this,(picker,year,month,dayOfMonth)->onceDate.setText(LocalDate.of(year,month+1,dayOfMonth).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),initialOnce.getYear(),initialOnce.getMonthValue()-1,initialOnce.getDayOfMonth()).show());form.addView(onceDate);
        CheckBox[] weekdays=new CheckBox[7];LinearLayout checks=column();for(int i=0;i<7;i++){weekdays[i]=new CheckBox(this);weekdays[i].setText(DAYS[i]);weekdays[i].setChecked(existing!=null&&existing.schedule.equals("WEEKDAYS")&&(existing.day&(1<<i))!=0);checks.addView(weekdays[i]);}form.addView(checks);
        cadence.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?>p){}public void onItemSelected(android.widget.AdapterView<?>p,View v,int pos,long id){checks.setVisibility(pos==1?View.VISIBLE:View.GONE);day.setVisibility(pos==3?View.VISIBLE:View.GONE);onceDate.setVisibility(pos==2?View.VISIBLE:View.GONE);}});
        new AlertDialog.Builder(this).setTitle(existing==null?"Nova tarefa":"Editar tarefa").setView(form).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(dialog,which)->{
            try{String taskName=name.getText().toString().trim();if(taskName.isEmpty())throw new IllegalArgumentException("Dê um nome para a tarefa.");long cents=parseMoney(amount.getText().toString());if(cents<=0)throw new IllegalArgumentException("O valor precisa ser maior que zero.");int selected=cadence.getSelectedItemPosition();String schedule=selected==0?"DAILY":selected==1?"WEEKDAYS":selected==2?"ONCE":"WEEKLY";int value=selected==1?0:selected==2?(int)LocalDate.parse(onceDate.getText().toString(),DateTimeFormatter.ofPattern("dd/MM/yyyy")).toEpochDay():selected==3?day.getSelectedItemPosition()+1:0;if(selected==1){for(int i=0;i<7;i++)if(weekdays[i].isChecked())value|=(1<<i);if(value==0)throw new IllegalArgumentException("Escolha pelo menos um dia.");}if(selected==2){LocalDate oneOff=LocalDate.ofEpochDay(value);LocalDate cycleEnd=LocalDate.parse(db.currentDates()[1]);if(oneOff.isBefore(LocalDate.now())||oneOff.isAfter(cycleEnd))throw new IllegalArgumentException("Escolha uma data entre hoje e o fim do ciclo.");}
                MesadaDb.Task t=new MesadaDb.Task(existing==null?0:existing.id,taskName,emoji.getSelectedItem().toString(),cents,schedule,value,true);long max=db.prospectiveMaximum(t,existing==null?0:existing.id);if(max>db.cap())throw new IllegalArgumentException("Essa tarefa faria o máximo do ciclo chegar a "+MesadaDb.money(max)+", acima do teto de "+MesadaDb.money(db.cap())+".");db.saveTask(t,LocalDate.now(),LocalDate.parse(db.currentDates()[1]));showTasks();
            }catch(Exception e){toast(e.getMessage());taskDialog(existing);}
        }).show();
    }

    private void showHistory(){startPage("Histórico da mesada");List<String> rows=db.history();List<Long> ids=db.historyIds();if(rows.isEmpty())addCard(line("Ainda não há ciclos encerrados."));for(int i=0;i<rows.size();i++){final long id=ids.get(i);addCard(line("📘  "+rows.get(i)));Button toggle=new Button(this);toggle.setText(rows.get(i).contains("Pago")?"Marcar como pendente":"Marcar como pago");toggle.setAllCaps(false);page.addView(toggle);toggle.setOnClickListener(v->{db.setPaid(id,rows.get((int)ids.indexOf(id)).contains("Pago")?false:true);showHistory();});}addButton("Voltar",NAVY,this::showHome);}

    private EditText field(String hint,boolean multiline){EditText e=new EditText(this);e.setHint(hint);e.setSingleLine(!multiline);e.setTextSize(16);e.setPadding(dp(8),dp(6),dp(8),dp(6));if(hint.contains("reais"))e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);return e;}
    private Spinner spinner(String[] values){Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values));return s;}
    private long parseMoney(String raw){String v=raw.trim().replace("R$","").replace(" ","").replace(".","").replace(',', '.');return Math.round(Double.parseDouble(v)*100);}
    private void toast(String message){Toast.makeText(this,message==null?"Não foi possível salvar. Confira os dados.":message,Toast.LENGTH_LONG).show();}
}
