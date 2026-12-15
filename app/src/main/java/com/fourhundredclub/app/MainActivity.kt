package com.fourhundredclub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val navy = Color(0xFF101B35)
private val gold = Color(0xFFFFC857)
private val subjects = listOf("Use of English","Mathematics","Physics","Chemistry","Biology","Agricultural Science","Economics","Commerce","Principles of Accounts","Government","Literature in English","Christian Religious Studies","Islamic Studies","History","Geography","Civic Education","Fine Art","Music","French","Hausa","Igbo","Yoruba","Home Economics","Computer Studies")
private data class Q(val text:String,val options:List<String>,val answer:Int,val explanation:String)
private val questions = listOf(
 Q("Which of the following best describes the main purpose of a constitution?",listOf("To regulate only trade","To provide a framework for government","To appoint all civil servants","To control private businesses"),1,"A constitution establishes the framework, powers and limits of government."),
 Q("Evaluate 3 + 4 × 2.",listOf("14","11","10","8"),1,"Multiplication comes before addition: 3 + 8 = 11."),
 Q("The basic unit of life is the",listOf("tissue","organ","cell","system"),2,"The cell is the basic structural and functional unit of living organisms."),
 Q("The SI unit of force is the",listOf("joule","watt","newton","pascal"),2,"Force is measured in newtons."),
 Q("A substance with pH 3 is",listOf("alkaline","neutral","acidic","a salt"),2,"A pH below 7 indicates an acidic solution."),
 Q("Choose the word nearest in meaning to 'brief'.",listOf("lengthy","concise","unclear","ordinary"),1,"Concise means brief but complete.")
)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); setContent { App() } }
}

@Composable private fun App() {
 var page by remember { mutableStateOf("home") }
 var chosen by remember { mutableStateOf(setOf("Use of English")) }
 var mode by remember { mutableStateOf("Practice") }
 var level by remember { mutableStateOf("JAMB-standard") }
 var count by remember { mutableIntStateOf(10) }
 var n by remember { mutableIntStateOf(0) }
 var answer by remember { mutableIntStateOf(-1) }
 var checked by remember { mutableStateOf(false) }
 var score by remember { mutableIntStateOf(0) }
 MaterialTheme(colorScheme=lightColorScheme(primary=navy,secondary=gold)) {
  Surface(Modifier.fillMaxSize(),color=Color(0xFFF4F6FA)) {
   when(page) {
    "subjects" -> Subjects(chosen,{chosen=it},{page="setup"},{page="home"})
    "setup" -> Setup(mode,{mode=it},level,{level=it},count,{count=it},{n=0;answer=-1;checked=false;score=0;page="exam"},{page="subjects"})
    "exam" -> Exam(n,count,chosen.firstOrNull() ?: "Use of English",answer,{answer=it},checked,{checked=true;if(answer==questions[n%questions.size].answer)score++},{if(n+1>=count)page="result" else {n++;answer=-1;checked=false}},{page="setup"})
    "result" -> Result(score,count,{page="home"},{n=0;answer=-1;checked=false;score=0;page="exam"})
    else -> Home({page="subjects"},{page="setup"})
   }
  }
 }
}

@Composable private fun Header() {
 Column(Modifier.fillMaxWidth().background(navy).padding(22.dp)) {
  Text("400CLUB",color=gold,fontSize=30.sp,fontWeight=FontWeight.Black)
  Text("PREPARE  •  PRACTISE  •  SCORE 400",color=Color.White,fontSize=11.sp)
 }
}
@Composable private fun Home(subjects:()->Unit,quick:()->Unit) {
 Column { Header(); Column(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
  Text("Welcome to your CBT preparation",fontSize=23.sp,fontWeight=FontWeight.Bold,color=navy)
  Card(colors=CardDefaults.cardColors(containerColor=navy)) { Column(Modifier.fillMaxWidth().padding(20.dp)) {
   Text("YOUR TARGET",color=gold,fontWeight=FontWeight.Bold); Text("400 / 400",color=Color.White,fontSize=34.sp,fontWeight=FontWeight.Black)
   Text("Four subjects • 180 questions • 2 hours",color=Color.White)
  } }
  Text("Choose subjects • Practise sample questions • Review explanations • Track your progress",color=navy)
  Button(onClick=subjects,modifier=Modifier.fillMaxWidth()){Text("SELECT SUBJECTS")}
  OutlinedButton(onClick=quick,modifier=Modifier.fillMaxWidth()){Text("QUICK SETUP")}
  Text("Preview build: question bank and full mock features are still in development.",color=Color.Gray,fontSize=12.sp)
 } }
}
@Composable private fun Subjects(chosen:Set<String>,update:(Set<String>)->Unit,next:()->Unit,back:()->Unit) {
 Column { Bar("Choose subjects",back)
  Text("Select up to four subjects. Use of English is compulsory for a full UTME mock.",Modifier.padding(16.dp),color=Color.DarkGray)
  LazyColumn(Modifier.weight(1f).padding(horizontal=12.dp)) { items(subjects) { s ->
   val yes=s in chosen
   Row(Modifier.fillMaxWidth().clickable { update(if(yes) chosen-s else if(chosen.size<4) chosen+s else chosen) }.padding(8.dp),verticalAlignment=Alignment.CenterVertically) {
    Checkbox(yes,{update(if(it&&chosen.size<4)chosen+s else chosen-s)}); Text(s)
   }; Divider()
  } }
  Button(onClick=next,enabled=chosen.isNotEmpty(),modifier=Modifier.fillMaxWidth().padding(16.dp)){Text("CONTINUE")}
 }
}
@Composable private fun Setup(mode:String,setMode:(String)->Unit,level:String,setLevel:(String)->Unit,count:Int,setCount:(Int)->Unit,start:()->Unit,back:()->Unit) {
 Column { Bar("Exam setup",back); Column(Modifier.weight(1f).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  Text("Number of questions",fontWeight=FontWeight.Bold)
  Row { listOf(10,20,40,60,180).forEach { FilterChip(count==it,{setCount(it)},label={Text(it.toString())}) } }
  Text("Difficulty",fontWeight=FontWeight.Bold)
  Row { listOf("Easy","Medium","JAMB-standard","Hard").forEach { FilterChip(level==it,{setLevel(it)},label={Text(it)}) } }
  Text("Mode",fontWeight=FontWeight.Bold)
  Row { listOf("Practice","Mock exam").forEach { FilterChip(mode==it,{setMode(it)},label={Text(it)}) } }
  Text("This preview uses a small sample question set. The full syllabus bank and timed mock are not yet implemented.",color=Color.DarkGray)
 }; Button(onClick=start,modifier=Modifier.fillMaxWidth().padding(16.dp)){Text("START CBT")} }
}
@Composable private fun Exam(n:Int,count:Int,subject:String,answer:Int,setAnswer:(Int)->Unit,checked:Boolean,check:()->Unit,next:()->Unit,exit:()->Unit) {
 val q=questions[n%questions.size]
 Column { Bar("CBT session",exit); Column(Modifier.weight(1f).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text("QUESTION "+(n+1)+" OF "+count,color=navy,fontWeight=FontWeight.Bold)
  Text("Subject: "+subject,color=Color.Gray,fontSize=12.sp)
  Text(q.text,fontSize=20.sp,fontWeight=FontWeight.SemiBold,color=navy)
  q.options.forEachIndexed { i,opt ->
   Card(Modifier.fillMaxWidth().clickable(enabled=!checked){setAnswer(i)},colors=CardDefaults.cardColors(containerColor=if(answer==i)Color(0xFFE2EAF8) else Color.White)) {
    Row(Modifier.padding(10.dp),verticalAlignment=Alignment.CenterVertically) { RadioButton(answer==i,{if(!checked)setAnswer(i)},enabled=!checked); Text(('A'+i).toString()+". "+opt) }
   }
  }
  if(checked) { Text(if(answer==q.answer)"Correct!" else "Correct answer: "+('A'+q.answer),color=navy,fontWeight=FontWeight.Bold); Text(q.explanation,color=Color.DarkGray) }
 }; Button(onClick=if(checked)next else check,enabled=if(checked)true else answer>=0,modifier=Modifier.fillMaxWidth().padding(16.dp)){Text(if(checked)"NEXT QUESTION" else "CHECK ANSWER")} }
}
@Composable private fun Result(score:Int,total:Int,home:()->Unit,retry:()->Unit) {
 Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
  Text("SESSION COMPLETED",color=navy,fontWeight=FontWeight.Bold); Text(score.toString()+" / "+total,fontSize=42.sp,fontWeight=FontWeight.Black,color=navy)
  Text("Sample practice score only. Not an official JAMB score.",color=Color.DarkGray)
  Button(onClick=retry,modifier=Modifier.fillMaxWidth()){Text("TRY AGAIN")}; OutlinedButton(onClick=home,modifier=Modifier.fillMaxWidth()){Text("HOME")}
 }
}
@Composable private fun Bar(title:String,back:()->Unit) {
 Row(Modifier.fillMaxWidth().background(navy).padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
  Text("‹",color=Color.White,fontSize=30.sp,modifier=Modifier.clickable{back()}.padding(end=16.dp)); Text(title,color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
 }
}