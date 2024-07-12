import ArrowDownIcon from "@/shared/layout-components/icon/ArrowDownIcon";
import React from "react";

export interface SelectOption {
  label: string;
  value: string;
}

interface UiDropdownProps {
  currentValue: string;
  setCurrentValue: (value: string) => void;
  label: string;
  options: SelectOption[];
}

export default function UiDropdown({
                                     currentValue,
                                     setCurrentValue,
                                     label,
                                     options
                                   }: UiDropdownProps) {
  return (
    <div className="hs-dropdown ti-dropdown">
      <button className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
              aria-expanded="false">
        {label} <ArrowDownIcon/>
      </button>
      <ul className="hs-dropdown-menu ti-dropdown-menu hidden" role="menu">
        {options.map((option) => (
          <li
            key={option.value}
            onClick={() => setCurrentValue(option.value)}
            className="cursor-pointer"
          >
            <p className={"ti-dropdown-item " + (currentValue === option.value ? "active" : "")}>
              {option.label}
            </p>
          </li>
        ))}
      </ul>
    </div>
  )
}
