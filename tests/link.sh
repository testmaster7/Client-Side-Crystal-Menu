for v in work/*;do n=${v#work/};mc=deps/$n/mc.jar; if [[ $n = 1.* ]];then mc=$(find "$v/run" -name client-intermediary.jar|head -1);fi
if [[ -s $mc ]];then java -cp 'deps/run/*:deps/boot' Link "$mc" out/*+$n.jar;fi;done
