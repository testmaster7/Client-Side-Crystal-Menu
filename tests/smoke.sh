set -e
v=$1; root=$PWD; dir=$root/work/$v/run;mkdir -p "$dir/mods"
cp out/*+$v.jar "$dir/mods/"
j=java
names="net.minecraft.client.multiplayer.MultiPlayerGameMode net.minecraft.client.multiplayer.ClientPacketListener net.minecraft.world.entity.LivingEntity net.minecraft.client.renderer.entity.EndCrystalRenderer"
cp="$root/deps/boot:$root/deps/$v/mc.jar:"
for f in $root/deps/run/*.jar;do [[ $f == */intermediary.jar ]] || cp="$cp:$f";done
case $v in
1.*)
 cp="$cp:$root/deps/$v/i.jar"
 names="$names net.minecraft.client.renderer.LevelRenderer"
 if [[ $v != 1.21 && $v != 1.21.1 ]]; then names="$names $(awk '$3~/\/EndCrystalModel$/{print $3}' deps/$v/map.tiny|tr / .)";fi
 names=$(awk -v names="$names" 'BEGIN{split(names,a," ");for(i in a)wanted[a[i]]=1} $1=="c"{gsub("/",".",$3);gsub("/",".",$4);if($3 in wanted)print $4}' deps/$v/map.tiny)
 ;;
*) j=java; names="$names net.minecraft.client.model.object.crystal.EndCrystalModel";if [[ $v == 26.1* ]];then names="$names net.minecraft.client.renderer.LevelRenderer";else names="$names net.minecraft.client.renderer.extract.LevelExtractor";fi;;
esac
for lib in "$root"/deps/"$v"/libs/*.jar;do [[ $lib == */asm-*.jar ]] || cp="$cp:$lib";done
cd "$dir"
"$j" -Djava.awt.headless=true -Xmx1050m -XX:ActiveProcessorCount=2 -cp "$cp" Smoke "$v" $names dev.testmaster7.crystals.Options dev.testmaster7.crystals.Visuals > "$root/work/$v/smoke.log" 2>&1
