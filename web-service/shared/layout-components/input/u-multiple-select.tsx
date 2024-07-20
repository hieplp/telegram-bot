import React from "react";
import {Option} from "@/shared/layout-components/input/u-select";
import dynamic from "next/dynamic";

const Select = dynamic(() => import("react-select"), {ssr: false});

interface UMultipleSelectProps {
  label?: string;
  options: Option[];
  disabled?: boolean;
  defaultValue?: Option;
  onChange: (value: string[]) => void;
}

export default function UMultipleSelect({
                                          label,
                                          options,
                                          disabled,
                                          defaultValue,
                                          onChange
                                        }: UMultipleSelectProps) {
  const handleChange = (selectedOptions: any) => {
    const optionIds = selectedOptions.map((option: any) => option.value)
    onChange(optionIds)
  }
  return (
    <div>
      <label className="form-label">
        {label}
      </label>
      <Select
        options={options}
        isMulti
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
