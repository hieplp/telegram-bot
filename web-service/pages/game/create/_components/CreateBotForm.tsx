import {GameFormData} from "@/pages/game/create/_components/CreateForm";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";

interface CreateBotFormProps {
  data: GameFormData;
  setData: (form: any) => void;
  disabled?: boolean;
}

export default function CreateBotForm({
                                        data,
                                        setData,
                                        disabled,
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

          <div className="col-span-6">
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

          <div className="col-span-6">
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

          <div className="col-span-6">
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

        </div>
      </div>
    </FullWidthLayout>
  )
}
