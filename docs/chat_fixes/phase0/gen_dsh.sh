#!/bin/bash
# Builds the DeepSeek Harness test chat through the dev app's bridge (adb forward tcp:18238 → 1238), like the app does.
# Uses Node for JSON (no Python; ADR-015).
H="x-ag$(cat /tmp/.antidev_tok)_9qx: 1"; B=http://127.0.0.1:18238/api/dsh
LOG=/tmp/phonescripts/gen_dsh.log
ID=$(cat /tmp/phonescripts/gen_dsh.id 2>/dev/null)
post() { curl -s -m ${3:-120} -H "$H" -H 'Content-Type: application/json' --data "$2" "$B$1"; }
if [ -z "$ID" ]; then
  ID="session-$(uuidgen | tr A-Z a-z)"; echo $ID > /tmp/phonescripts/gen_dsh.id
  post /start '{}' 300 >> $LOG; echo >> $LOG
  post /rpc "{\"method\":\"session/working-directory/set\",\"params\":{\"sessionId\":\"$ID\",\"path\":\"/data/user/0/ai.antidev/files/home/projects/perftest\"}}" >> $LOG; echo >> $LOG
  post /approvals "{\"session_id\":\"$ID\",\"mode\":\"full\"}" >> $LOG; echo >> $LOG
fi
n=0
while IFS= read -r P; do
  n=$((n+1))
  [ -f /tmp/phonescripts/gen_stop ] && { echo stopped >> $LOG; exit 0; }
  [ $n -le $(cat /tmp/phonescripts/gen_dsh.done 2>/dev/null || echo 0) ] && continue
  echo "=== turn $n $(date +%H:%M:%S) $ID" >> $LOG
  body=$(ID="$ID" P="$P" node -e 'const {ID,P}=process.env; process.stdout.write(JSON.stringify({method:"session/query",params:{sessionId:ID,contentBlocks:[{type:"text",text:P}]},timeout_ms:600000}))')
  post /rpc "$body" 620 | head -c 400 >> $LOG; echo >> $LOG
  # wait until the chat has this turn and is not running
  for i in $(seq 1 720); do
    sleep 5
    info=$(curl -s -m 20 -H "$H" $B/sessions | ID="$ID" node -e 'const fs=require("fs"); try { const j=JSON.parse(fs.readFileSync(0,"utf8")); const x=(j.sessions||[]).find(x=>x.id===process.env.ID); console.log(x ? `${x.turns} ${x.running}` : "0 True"); } catch { console.log("0 True"); }' 2>/dev/null || echo "0 True")
    t=${info% *}; r=${info#* }
    [ "${t:-0}" -ge $n ] && [ "$r" = "false" -o "$r" = "False" ] && break
  done
  last=$(curl -s -m 60 -H "$H" "$B/transcript?session=$ID&tail=1" | node -e 'const fs=require("fs"); try { const j=JSON.parse(fs.readFileSync(0,"utf8")); const ev=(j.transcript&&j.transcript.events)||[]; const e=ev.filter(x=>x.type==="turn/end"); console.log(e.length ? JSON.stringify(e[e.length-1].data.reason).slice(0,300) : "none"); } catch { console.log("none"); }' 2>/dev/null || echo "none")
  echo "turn end: $last" >> $LOG
  case "$last" in *'"error"'*) echo "STOP on error" >> $LOG; exit 1;; esac
  echo "=== turn $n done $(date +%H:%M:%S) status=$st" >> $LOG
  echo $n > /tmp/phonescripts/gen_dsh.done
done < /tmp/phonescripts/prompts.txt
echo "ALL DONE" >> $LOG
