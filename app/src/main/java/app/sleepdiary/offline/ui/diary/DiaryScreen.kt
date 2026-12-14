package app.sleepdiary.offline.ui.diary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.sleepdiary.offline.domain.validation.DiaryValidator
import app.sleepdiary.offline.ui.theme.LocalSleepDiaryPalette
import app.sleepdiary.offline.ui.theme.OrangeBackground
import app.sleepdiary.offline.ui.theme.OrangeCard
import app.sleepdiary.offline.ui.theme.OrangeGradientTitle
import app.sleepdiary.offline.ui.theme.OrangeHelpButton
import app.sleepdiary.offline.ui.theme.OrangePrimaryButton
import app.sleepdiary.offline.ui.theme.OrangeSecondaryButton
import app.sleepdiary.offline.ui.theme.OrangeSmallButton
import app.sleepdiary.offline.ui.theme.SleepyMoon
import java.time.*
import java.time.format.DateTimeFormatter

const val DIARY_HINT="按记忆大致估计即可。尤其不要为了记录，在夜间特意查看时间、手表、手环或睡眠设备。"
const val CONSISTENCY_TITLE="这些数字可能有一项选错了。"
const val CONSISTENCY_BODY="你填写的入睡耗时和夜间清醒时长，加起来已经超过了从“开始尝试入睡”到“最后醒来”的总时间。因为这些本来就是估计值，可以有误差。你可以返回检查，也可以确认按当前估计保存。"
val QUALITY_LABELS=listOf("很差","较差","一般","较好","很好")
val FIELD_HELP=listOf(
 "指你进入平时准备睡觉的位置，比如上床。它可能早于你真正开始尝试睡觉的时间。例如上床以后还看了一会儿手机，这两个时间就会不同。",
 "从躺到睡觉位置开始，到你真正开始尝试入睡，大约经过多久。选择估计值即可。",
 "从你真正开始尝试睡觉，到你觉得自己睡着，大概用了多久。按印象估计即可。",
 "指真正睡着以后，到最后一次醒来之前，大概醒过几次。",
 "把这些夜里醒来的清醒时间大概加起来。不需要准确计时。",
 "指这次醒来以后，没有再真正睡着的那一次。",
 "从最后一次醒来到离开床或平时睡觉的位置，大约经过多久。",
 "只按你自己的总体感觉选择，不需要根据手环或其他设备判断。")
val TIME_FIELDS=listOf(DiaryField.BED,DiaryField.FINAL)
val RELATIVE_FIELDS=listOf(DiaryField.TRY,DiaryField.OUT)
val TIME_IDS=mapOf("bedEnteredAtLocal" to DiaryField.BED,"trySleepAtLocal" to DiaryField.TRY,"finalAwakeningAtLocal" to DiaryField.FINAL,"outOfBedAtLocal" to DiaryField.OUT)
fun fieldValue(form:DiaryForm,field:DiaryField):String=when {
 field in TIME_FIELDS -> form.time(field)?.format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))?:"未填写"
 field in RELATIVE_FIELDS -> form.delay(field)?.let{if(field==DiaryField.TRY&&it==0)"几乎立刻" else "约 $it 分钟"}?:"未填写"
 else -> form.number(field)?.let{if(field==DiaryField.QUALITY)QUALITY_LABELS[it-1]else "$it ${field.unit}"}?:"未填写"
}

@Composable
fun DiaryScreen(state:DiaryUiState,onTime:(DiaryField,LocalDateTime)->Unit,onNumber:(DiaryField,Int)->Unit,onComment:(String)->Unit,
 onSave:(Boolean)->Unit,onDismissWarning:()->Unit,onSettings:()->Unit,onDelay:(DiaryField,Int)->Unit = { _, _ -> }) {
 var active by rememberSaveable {mutableStateOf<String?>(null)}
 var other by rememberSaveable {mutableStateOf<String?>(null)}
 var help by rememberSaveable {mutableStateOf<String?>(null)}
 var commentExpanded by rememberSaveable {mutableStateOf(false)}
 var advancedTime by rememberSaveable {mutableStateOf<String?>(null)}
 val list=rememberLazyListState()
 // Relations can be checked as soon as both values exist; placeholders remain UI-only.
 val f=state.form
 val conflicts=buildList {
  fun pair(a:LocalDateTime?,b:LocalDateTime?,x:DiaryField,y:DiaryField){if(a!=null&&b!=null&&a>b)add(Triple(x,y,"‘${y.label}’不能早于‘${x.label}’。"))}
  pair(f.bed,f.time(DiaryField.TRY),DiaryField.BED,DiaryField.TRY);pair(f.time(DiaryField.TRY),f.final,DiaryField.TRY,DiaryField.FINAL);pair(f.final,f.time(DiaryField.OUT),DiaryField.FINAL,DiaryField.OUT)
 }
 val firstError=state.missing?:conflicts.firstOrNull()?.first
 val palette=LocalSleepDiaryPalette.current
 LaunchedEffect(state.message,firstError){if(state.message!=null)firstError?.let{list.animateScrollToItem(it.ordinal)}}
 Column(Modifier.fillMaxSize().testTag("diary_screen")) {
  Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){OrangeGradientTitle("睡眠日记",Modifier.weight(1f).padding(top=12.dp),MaterialTheme.typography.titleLarge);SleepyMoon(Modifier.size(36.dp));Spacer(Modifier.width(4.dp));OrangeSmallButton("设置",onSettings,enabled=!state.busy)}
  Column(Modifier.fillMaxWidth().padding(horizontal=20.dp)){Text("点下面任意一项填写",style=MaterialTheme.typography.labelLarge,color=palette.primary,modifier=Modifier.padding(top=4.dp));Row(verticalAlignment=Alignment.CenterVertically){Text(DIARY_HINT,Modifier.weight(1f).padding(vertical=8.dp).testTag("diary_estimate_hint"),style=MaterialTheme.typography.bodySmall,color=LocalSleepDiaryPalette.current.onSurfaceVariant);OrangeHelpButton("记录说明",{help=DIARY_HINT},symbol="ⓘ")}}
  LazyColumn(state=list,modifier=Modifier.weight(1f).fillMaxWidth().testTag("diary_fields"),contentPadding=PaddingValues(horizontal=20.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   items(DiaryField.entries,key={it.name}){field->
    val errors=conflicts.filter{it.first==field||it.second==field}
    val labelColor=if(errors.isNotEmpty())MaterialTheme.colorScheme.error else palette.onSurfaceVariant
    val borderColor=if(errors.isNotEmpty())MaterialTheme.colorScheme.error else palette.outlineVariant
    val shown=fieldValue(f,field)
    val empty=shown=="未填写"
    OrangeCard(Modifier.testTag("field_${field.name}").semantics{if(errors.isNotEmpty())error(errors.first().third)},contentPadding=PaddingValues(horizontal=16.dp,vertical=14.dp)) {
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
      Text(field.label,Modifier.weight(1f),color=labelColor,style=MaterialTheme.typography.bodyMedium)
      OrangeHelpButton(field.label+"帮助",{help=FIELD_HELP[field.ordinal]},symbol="?")
     }
     Spacer(Modifier.height(4.dp))
     Row(
      Modifier.fillMaxWidth().heightIn(min=64.dp)
       .clip(RoundedCornerShape(14.dp))
       .background(palette.surfaceVariant.copy(alpha=0.55f))
       .border(1.dp,borderColor,RoundedCornerShape(14.dp))
       .clickable(enabled=!state.busy,role=Role.Button){active=field.name}
       .padding(horizontal=16.dp,vertical=12.dp)
       .testTag(if(field in TIME_FIELDS)"time_${field.name}" else "input_${field.name}")
       .semantics{contentDescription=field.label;stateDescription=shown},
      verticalAlignment=Alignment.CenterVertically,
     ){
      Text(
       text=if(empty)"点击填写" else shown,
       modifier=Modifier.weight(1f),
       color=if(errors.isNotEmpty())MaterialTheme.colorScheme.error else if(empty)palette.primary else palette.onSurface,
       style=MaterialTheme.typography.titleMedium,
      )
      Text("›",style=MaterialTheme.typography.titleLarge,color=if(errors.isNotEmpty())MaterialTheme.colorScheme.error else palette.primary)
     }
     errors.forEach{Text(it.third,Modifier.padding(top=4.dp),color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)}
     if(state.missing==field)Text("请先完成这项记录",Modifier.padding(top=4.dp),color=MaterialTheme.colorScheme.error)
      if(field==DiaryField.BED && f.bedPrefilled)Text("已沿用上次的入床时间；点击可修改。",Modifier.padding(top=4.dp).testTag("bed_prefilled_hint"),color=palette.primary,style=MaterialTheme.typography.bodySmall)
    }
   }
   item{TextButton(onClick={commentExpanded=!commentExpanded},enabled=!state.busy,modifier=Modifier.heightIn(min=56.dp)){Text("＋ 有什么特殊情况吗？（可选）")};if(commentExpanded){OrangeCard{Text("如果昨晚有和平时明显不同的情况，可以简单记一句；没有就不用填写。",style=MaterialTheme.typography.bodySmall,color=palette.onSurfaceVariant);Spacer(Modifier.height(8.dp));CommentTextInput(f.comment?:"",onComment,"特殊情况备注（可选）","comment",enabled=!state.busy)}}}
  }
  state.message?.let{Text(if(conflicts.isNotEmpty())conflicts.first().third else it,Modifier.padding(horizontal=20.dp).semantics{liveRegion=LiveRegionMode.Polite},color=if(conflicts.isNotEmpty())MaterialTheme.colorScheme.error else palette.onSurfaceVariant)}
  OrangePrimaryButton(if(state.busy)"正在保存…" else "保存记录",{onSave(false)},Modifier.padding(horizontal=20.dp,vertical=16.dp).testTag("save_diary"),enabled=!state.busy)
 }
 active?.let {name->val field=DiaryField.valueOf(name)
  if(field in TIME_FIELDS)TimePickerDialog(field,f.pickerPosition(field),onDismiss={active=null},onConfirm={onTime(field,it);active=null})
  else if(field in RELATIVE_FIELDS) ChoiceListDialog(
   title=field.label,
   tag=field.name,
   onDismiss={active=null},
   footer={
    OrangeSecondaryButton("其他",{other=field.name;active=null},Modifier.fillMaxWidth().testTag("other_${field.name}"))
    TextButton(onClick={advancedTime=field.name;active=null},modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)){Text("调整具体日期和时间")}
   }
  ){
   DurationChoiceIntro(field,f.delay(field))
   DURATION_QUICK_CHOICES.forEach { value ->
    val label=if(field==DiaryField.TRY&&value==0)"0 分钟（几乎立刻）" else "$value 分钟"
    Choice(field,value,label,f.delay(field),onSelect={onDelay(field,value);active=null})
   }
  }
  else ChoiceListDialog(
   title=field.label,
   tag=field.name,
   onDismiss={active=null},
   footer={
    if(field!=DiaryField.QUALITY)OrangeSecondaryButton(if(field==DiaryField.COUNT)"更多" else "其他",{other=field.name;active=null},Modifier.fillMaxWidth().testTag("other_${field.name}"))
   }
  ){
   when {
    field==DiaryField.QUALITY -> Text("只按自己的总体感觉选择。",style=MaterialTheme.typography.bodyMedium,color=palette.onSurfaceVariant)
    field==DiaryField.COUNT -> Text("选一个最接近的次数即可。",style=MaterialTheme.typography.bodyMedium,color=palette.onSurfaceVariant)
    else -> DurationChoiceIntro(field,f.number(field))
   }
   if(field==DiaryField.QUALITY)QUALITY_LABELS.forEachIndexed{i,label->Choice(field,i+1,label,f.number(field),onSelect={onNumber(field,i+1);active=null})}
   else {
    val values=if(field==DiaryField.COUNT)(0..5).toList() else DURATION_QUICK_CHOICES
    values.forEach { value ->
     val label=if(field==DiaryField.COUNT)"$value 次" else "$value 分钟"
     Choice(field,value,label,f.number(field),onSelect={onNumber(field,value);active=null})
    }
   }
  }
 }
  other?.let{val field=DiaryField.valueOf(it);NumberPickerDialog(field,if(field in RELATIVE_FIELDS)f.delay(field) else f.number(field),onDismiss={other=null},onConfirm={if(field in RELATIVE_FIELDS)onDelay(field,it) else onNumber(field,it);other=null})}
  advancedTime?.let { name -> val field=DiaryField.valueOf(name);TimePickerDialog(field,f.time(field)?:f.pickerPosition(field),advancedInitially=true,onDismiss={advancedTime=null},onConfirm={onTime(field,it);advancedTime=null}) }
 help?.let{AlertDialog(onDismissRequest={help=null},text={Text(it)},confirmButton={Button(onClick={help=null},modifier=Modifier.heightIn(min=48.dp)){Text("知道了")}})}
 if(state.warning)AlertDialog(onDismissRequest=onDismissWarning,title={Text(CONSISTENCY_TITLE)},text={Text(CONSISTENCY_BODY)},confirmButton={Button(onClick={onSave(true)},modifier=Modifier.heightIn(min=48.dp)){Text("仍按估计保存")}},dismissButton={OutlinedButton(onClick=onDismissWarning,modifier=Modifier.heightIn(min=48.dp)){Text("返回检查")}})
}
@Composable
private fun DurationChoiceIntro(field:DiaryField,current:Int?) {
 val palette=LocalSleepDiaryPalette.current
 Text("按大概记忆选择即可；每段 15 分钟。",style=MaterialTheme.typography.bodyMedium,color=palette.onSurfaceVariant)
 if(current!=null)when {
  !isQuarterHour(current) -> Text(
   "当前记录约 $current 分钟。直接关闭会保留原值；只有选择新的 15 分钟估计才会更新。",
   style=MaterialTheme.typography.bodySmall,
   color=palette.primary,
  )
  current !in DURATION_QUICK_CHOICES -> Text(
   "当前记录约 $current 分钟；可用“其他”保留或调整。",
   style=MaterialTheme.typography.bodySmall,
   color=palette.primary,
  )
 }
}

@Composable
private fun ChoiceListDialog(
 title:String,
 tag:String,
 onDismiss:()->Unit,
 footer:@Composable ColumnScope.()->Unit={},
 content:@Composable ColumnScope.()->Unit
) {
 val palette=LocalSleepDiaryPalette.current
 Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false)) {
  OrangeBackground(Modifier.fillMaxSize()) {
   Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal=20.dp,vertical=12.dp)) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
     SleepyMoon(Modifier.size(32.dp))
     Spacer(Modifier.width(8.dp))
     Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,color=palette.onBackground)
     TextButton(onClick=onDismiss,modifier=Modifier.heightIn(min=56.dp).testTag("choice_close_$tag")){Text("关闭")}
    }
    HorizontalDivider(color=palette.outlineVariant)
    Column(
     Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical=12.dp).testTag("choices_$tag"),
     verticalArrangement=Arrangement.spacedBy(8.dp)
    ){content()}
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)){footer()}
   }
  }
 }
}

@Composable private fun Choice(field:DiaryField,value:Int,label:String,current:Int?,onSelect:()->Unit){
 val palette=LocalSleepDiaryPalette.current
 val selected=current==value
 val shape=RoundedCornerShape(18.dp)
 Surface(
  modifier=Modifier.fillMaxWidth().heightIn(min=64.dp).clip(shape)
   .clickable(role=Role.Button,onClick=onSelect)
   .testTag("choice_${field.name}_$value")
   .semantics{this.selected=selected;contentDescription=field.label+" "+label},
  shape=shape,
  color=if(selected)palette.surfaceAccent else palette.surface,
  border=BorderStroke(1.dp,if(selected)palette.primary.copy(alpha=0.45f) else palette.outlineVariant),
 ){
  Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=14.dp),verticalAlignment=Alignment.CenterVertically){
   Text(label,Modifier.weight(1f),style=MaterialTheme.typography.bodyLarge,color=palette.onSurface)
   if(selected)Text("已选",style=MaterialTheme.typography.labelMedium,color=palette.primary)
  }
 }
}
