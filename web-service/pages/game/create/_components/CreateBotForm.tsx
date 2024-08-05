import {GameFormData} from "@/pages/game/create/_components/CreateForm";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import USelect, {Option} from "@/shared/layout-components/input/u-select";

interface CreateBotFormProps {
  data: GameFormData;
  setData: (form: any) => void;
  disabled?: boolean;
  queryIdOptions: Option[];
}

export default function CreateBotForm({
                                        data,
                                        setData,
                                        disabled,
                                        queryIdOptions
                                      }: CreateBotFormProps) {
  const updateData = (key: string, value: any) => {
    setData({
      ...data,
      [key]: value
    })
  }

  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Bot
        </div>
      </div>

      <div className="box-body">
        <div className="grid grid-cols-12 sm:gap-3 mb-4">

          <div className="md:col-span-6 col-span-12">
            <label htmlFor="botPeer" className="form-label">
              Peer
            </label>
            <input
              name="botPeer"
              type="text"
              className="form-control"
              placeholder="HamsterCombat"
              value={data.botPeer}
              onChange={(e) => updateData("botPeer", e.target.value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <label htmlFor="botUrl" className="form-label">
              Url
            </label>
            <input
              name="botUrl"
              type="text"
              className="form-control"
              placeholder="Bot Url"
              value={data.botUrl}
              onChange={(e) => updateData("botUrl", e.target.value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <label htmlFor="botRef" className="form-label">
              Ref
            </label>
            <input
              name="botRef"
              type="text"
              className="form-control"
              placeholder="Bot Ref"
              value={data.botRef}
              onChange={(e) => updateData("botRef", e.target.value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="QueryId Type"
              value={data.queryIdType}
              options={queryIdOptions}
              onChange={(value) => updateData("queryIdType", value)}
              disabled={disabled}
            />
          </div>

        </div>
      </div>
    </FullWidthLayout>
  )
}
