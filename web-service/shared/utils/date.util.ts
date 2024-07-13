const DateUtil = {
  toDDMMYYYY: (date?: Date) => {
    if (!date) return ""
    return `${date.getDate()}/${date.getMonth() + 1}/${date.getFullYear()}`
  },

  toFormattedString: (date?: Date) => {
    if (!date) return "";
    date = new Date(date);
    const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
    const monthName = months[date.getMonth()];
    return `${monthName} ${date.getDate()} ${date.getFullYear()}`;
  }
}

export default DateUtil;
