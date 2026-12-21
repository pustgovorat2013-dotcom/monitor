#!/system/bin/sh
SEL=$(getenforce 2>/dev/null || echo "unknown")
MHI_DIAG=$(ls /sys/bus/mhi/devices/ 2>/dev/null | grep -i diag | tr '\n' ',' | sed 's/,$//')
DIAG_ROUTER=$(ps -A 2>/dev/null | awk '/diag-router/{print $2; exit}')
QMS=$(ps -A 2>/dev/null | awk '/vendor\.xiaomi\.modem\.qms@1\.0-service/{print $2; exit}')
AVC_CNT=$(logcat -d 2>/dev/null | grep -ciE 'avc:.*(radio|qti|diag|oemhook|extphone|mhi|qrtr)' || echo 0)

REG_EXCERPT=$(dumpsys telephony.registry 2>/dev/null | grep -oE '(CellIdentity(Lte|Nr|Wcdma|Gsm)|mPci|mPsc|mEarfcn|mNrarfcn|mUarfcn|mArfcn|mBandwidth|mChannelNumber|rssi|rsrp|rsrq|rssnr)=[^ ,}\]]+' | head -n 25 | tr '\n' ' ' | sed 's/"/\\"/g')
RADIO_TAIL=$(logcat -b radio -d -t 10 2>/dev/null | tr '\n' ' ' | sed 's/"/\\"/g')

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
