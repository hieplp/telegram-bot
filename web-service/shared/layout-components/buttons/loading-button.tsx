import React from "react";

type LoadingButtonProps = {
  loading: boolean,
  label: string
  onClick: () => void,
  className?: string,
  disabled?: boolean
} & React.ButtonHTMLAttributes<HTMLButtonElement>

export default function LoadingButton({
                                        loading,
                                        label,
                                        onClick,
                                        className,
                                        disabled,
                                        ...rest
                                      }: LoadingButtonProps) {
  return (
    <button
      className={`ti-btn ${className} ${loading ? "ti-btn-loader" : ""}`}
      onClick={onClick}
      disabled={loading || disabled}
      {...rest}
    >
      <span className="">{label}</span>
      {loading && (
        <span className="loading">
          <i className="ri-loader-2-fill text-[1rem] animate-spin"></i>
        </span>
      )}
    </button>
  )
}
