import React, {useMemo} from "react";
import dynamic from "next/dynamic";

const Select = dynamic(() => import("react-select"), {ssr: false});

export interface Option {
  value: string;
  label: string;
}

interface USelectProps {
  value?: string;
  label?: string;
  options: Option[];
  onChange: (value: string) => void;
  disabled?: boolean;
  defaultValue?: Option;
}

export default function USelect({
                                  value,
                                  label,
                                  options,
                                  onChange,
                                  disabled,
                                  defaultValue
                                }: USelectProps) {

  const handleChange = (selectedOption: Option) => {
    onChange(selectedOption.value)
  }

  const defaultOption = useMemo(() => {
    return options?.find(option => option.value === value)
  }, [options, value])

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
        defaultValue={defaultOption ?? defaultValue}
        isDisabled={disabled}
      />
    </div>
  )
}
