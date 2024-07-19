import React from "react";
import dynamic from "next/dynamic";

const Select = dynamic(() => import("react-select"), {ssr: false});

export interface Option {
  value: string;
  label: string;
}

interface USelectProps {
  label?: string;
  options: Option[];
  onChange: (value: string) => void;
  disabled?: boolean;
  defaultValue?: Option;
}

export default function USelect({
                                  label,
                                  options,
                                  onChange,
                                  disabled,
                                  defaultValue
                                }: USelectProps) {

  const handleChange = (selectedOption: Option) => {
    onChange(selectedOption.value)
    console.log(`Option selected:`, selectedOption);
  }

  return (
    <div>
      <label className="form-label">
        {label}
      </label>
      <Select
        options={options}
        classNamePrefix='Select2'
        menuPlacement='auto'
        onChange={(selectedOption: any) => handleChange(selectedOption)}
        className=""
        defaultValue={defaultValue}
        isDisabled={disabled}
      />
    </div>
  )
}
