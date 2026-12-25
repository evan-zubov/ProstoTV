for k in 21 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22 22; do
 dumpsys window | grep mCurrentFocus | grep -q local.prostotv || exit 1
 input keyevent $k
 sleep 1.65
 logcat -d -s ProstoTV | tail -2
done
