#!/system/bin/sh
SEL=$(getenforce 2>/dev/null || echo "unknown")
MHI_DIAG=$(ls /sys/bus/mhi/devices/ 2>/dev/null | grep -i diag | tr '\n' ',' | sed 's/,$//')
DIAG_ROUTER=$(ps -A 2>/dev/null | awk '/diag-router/{print $2; exit}')
QMS=$(ps -A 2>/dev/null | awk '/vendor\.xiaomi\.modem\.qms@1\.0-service/{print $2; exit}')
AVC_CNT=$(logcat -d 2>/dev/null | grep -ciE 'avc:.*(radio|qti|diag|oemhook|extphone|mhi|qrtr)' || echo 0)

REG_RAW=$(dumpsys telephony.registry 2>/dev/null)
REG_EXCERPT=$(printf '%s\n' "$REG_RAW" | grep -oE '(mChannelNumber|mBandwidth|mOperatorAlphaShort|overrideNetwork|rssi|rsrp|rsrq|rssnr|cqiTableIndex|mRegistered)=[^ ,}\]]+' | head -n 30 | tr '\n' ' ' | sed 's/"/\\"/g')
RADIO_TAIL=$(logcat -b radio -d -t 10 2>/dev/null | grep -oE '(overrideNetwork=[A-Z_]+|mChannelNumber=[0-9]+|mCellBandwidths=\[[^]]+\])' | tail -n 10 | tr '\n' ' ' | sed 's/"/\\"/g')

cat <<EOF
{
  "ts": "$(date +%s)",
  "selinux": "$SEL",
  "mhi_diag": "$MHI_DIAG",
  "diag_router_pid": "$DIAG_ROUTER",
  "qms_pid": "$QMS",
  "avc_denied_count": $AVC_CNT,
  "registry_excerpt": "$REG_EXCERPT",
  "radio_tail": "$RADIO_TAIL"
}
EOF
