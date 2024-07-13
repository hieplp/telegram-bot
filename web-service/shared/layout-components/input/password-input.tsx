import React from "react";

type PasswordInputProps = {
  label: string,
  value: string,
  onChange: (value: string) => void,
  disabled?: boolean
}

export default function PasswordInput({
                                        label,
                                        value,
                                        onChange,
                                        disabled
                                      }: PasswordInputProps) {

  const [passwordVisible, setPasswordVisible] = React.useState(false)

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    onChange(e.target.value)
  }

  return (
    <div>
      <label className="form-label">
        {label}
      </label>

      <div className="input-group">
        <input
          name="password"
          type={(passwordVisible) ? 'text' : "password"}
          value={value}
          onChange={handleChange}
          className="form-control form-control-lg !rounded-s-m"
          placeholder="*********"
          disabled={disabled}
        />
        <button
          onClick={() => setPasswordVisible(!passwordVisible)}
          aria-label="button"
          className="ti-btn ti-btn-light !rounded-s-none !mb-0"
          type="button"
          disabled={disabled}
        >
          <i className={`${passwordVisible ? 'ri-eye-line' : 'ri-eye-off-line'} align-middle`}></i>
        </button>
      </div>
    </div>
  )
}
