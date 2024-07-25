import DatePicker from "react-datepicker";
import React from "react";

interface UDatePickerProps {
  value?: Date;
  onChange: (date: any) => void;
  label: string;
  disabled?: boolean;
}

export default function UDatePicker({
                                      value,
                                      onChange,
                                      label,
                                      disabled
                                    }: UDatePickerProps) {
  return (
    <div>
      <label className="form-label">{label}</label>
      <div className="input-group">
        <div className="input-group-text text-muted"><i className="ri-calendar-line"></i></div>
        <DatePicker
          selected={value}
          onChange={(date) => onChange(date)}
          className="ti-form-input ltr:rounded-l-none rtl:rounded-r-none focus:z-10"
          dateFormat="dd/MM/yyyy"
          disabled={disabled}
        />
      </div>
    </div>
  );
}
