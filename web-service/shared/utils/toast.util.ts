import {toast} from "react-toastify";

const ToastUtil = {
  success: (message: string) => {
    toast(message, {
      type: "success"
    })
  },

  error: (message: string) => {
    toast(message, {
      type: "error"
    })
  }
}

export default ToastUtil;
