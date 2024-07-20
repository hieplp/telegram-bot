import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";

interface AdditionFormProps {
  data: { key: string, value: string }[];
  setData: (form: any) => void;
}

export function AdditionalInformationForm({
                                            data,
                                            setData
                                          }: AdditionFormProps) {

  const handleUpdateData = (index: number, key: string, value: string) => {
    const newData = [...data];
    console.log(newData)
    newData[index] = {key, value};
    console.log(newData)
    setData(newData);
  }

  const handleRemoveData = (index: number) => {
    const newData = [...data];
    newData.splice(index, 1);
    setData(newData);
  }

  const handleAddData = () => {
    setData([...data, {key: '', value: ''}]);
  }

  return (
    <FullWidthLayout>
      <div className="box-header items-center justify-between">
        <div className="box-title">
          Additional Information
        </div>

        <button
          aria-label="button"
          className="ti-btn ti-btn-primary !rounded-s-none !mb-0"
          type="button"
          onClick={handleAddData}
        >
          <i className="ri-add-box-line"></i>
        </button>
      </div>

      <div className="box-body">
        <div className="space-y-2">
          {data.map((item, index) => (
            <div className="input-group" key={index}>
              <input
                type="text"
                className="form-control form-control-lg !rounded-s-m"
                value={item.key}
                placeholder={"Key"}
                onChange={(e) => handleUpdateData(index, e.target.value, item.value)}
              />
              <input
                type="text"
                className="form-control form-control-lg !rounded-s-m"
                value={item.value}
                placeholder={"Value"}
                onChange={(e) => handleUpdateData(index, item.key, e.target.value)}
              />
              <button
                aria-label="button"
                className="ti-btn ti-btn-danger !rounded-s-none !mb-0"
                type="button"
                onClick={() => handleRemoveData(index)}
              >
                <i className="ri-delete-bin-2-line"></i>
              </button>
            </div>
          ))}
        </div>
      </div>
    </FullWidthLayout>
  )
}
