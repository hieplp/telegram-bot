import {toast} from "react-toastify";

const ToastUtil = {
  success: (message: string) => {
    toast(message, {
      type: "success",
      pauseOnFocusLoss: false,
      autoClose: 1000
    })
  },

  error: (message: string) => {
    toast(message, {
      type: "error",
      pauseOnFocusLoss: false,
      autoClose: 1000
    })
  }
}

export default ToastUtil;
