/**
 * 把后端返回的时间字符串格式化为本地可读时间。
 * 后端返回形如 2026-11-27T16:11:09，没有时区后缀，
 * 浏览器会按本地时间解析，这里统一显示为 YYYY-MM-DD HH:mm:ss。
 */
export function formatDateTime(value) {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return value;
  }

  const pad = (number) => String(number).padStart(2, "0");

  return [
    `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`,
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`,
  ].join(" ");
}
