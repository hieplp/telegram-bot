import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import ReplaceProxyData from "@/pages/proxy/replace/_types/ReplaceProxyData";

interface ReplaceFormProps {
  updateForm: (data: ReplaceProxyData[]) => void;
  disabled?: boolean;
}

export default function ReplaceForm({
                                      updateForm,
                                      disabled
                                    }: ReplaceFormProps) {

  const [data, setData] = React.useState("")

  const [format, setFormat] = React.useState("host:port:username:password:oldHost")

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const onDataChange = (value: string) => {
    setData(value)
    const list = value.split("\n")
      .map((line) => {
        const [host, port, username, password, oldHost] = line.split(":")
        return {host, port: Number(port), username, password, oldHost}
      });
    console.log(list)
    updateForm(list)
  }

  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Replace
        </div>
      </div>

      <div className="box-body">
        <div className="grid grid-cols-12 sm:gap-3 mb-4">

          <div className="col-span-12">
            <label htmlFor="quickAddFormat" className="form-label">
              Format
            </label>
            <input
              name="quickAddFormat"
              type="text"
              className="form-control"
              placeholder="host:port:username:password"
              value={format}
              onChange={(e) => setFormat(e.target.value)}
              disabled={disabled}
            />
          </div>

          <div className="col-span-12">
            <label htmlFor="proxies" className="form-label">Proxies</label>
            <textarea
              name="proxies"
              className="form-control"
              rows={5}
              value={data}
              onChange={(e) => onDataChange(e.target.value)}
              disabled={disabled}
            ></textarea>
          </div>

        </div>
      </div>
    </FullWidthLayout>
  )
}
