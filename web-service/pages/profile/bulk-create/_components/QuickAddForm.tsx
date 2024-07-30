import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import USelect, {Option} from "@/shared/layout-components/input/u-select";
import ProfileType from "@/shared/constants/ProfileType";
import UMultipleSelect from "@/shared/layout-components/input/u-multiple-select";
import {ProfileFormData} from "@/pages/profile/create/_components/CreateForm";
import ProfileLocation from "@/shared/constants/ProfileLocation";

interface QuickAddFormProps {
  setProfiles: (profiles: ProfileFormData[]) => void;
  proxyOptions: Option[];
  shopOptions: Option[];
  groupOptions: Option[];
  typeOptions: Option[];
  locationOptions: Option[];
  disabled?: boolean;
}

export default function QuickAddForm({
                                       setProfiles,
                                       proxyOptions,
                                       groupOptions,
                                       shopOptions,
                                       typeOptions,
                                       locationOptions,
                                       disabled
                                     }: QuickAddFormProps) {

  const [data, setData] = React.useState("")

  const [type, setType] = React.useState(ProfileType.TELEGRAM)

  const [shopId, setShopId] = React.useState("")

  const [proxies, setProxies] = React.useState<string[]>([])

  const [groupId, setGroupId] = React.useState("")

  const [description, setDescription] = React.useState("")

  const [location, setLocation] = React.useState(ProfileLocation.VN)

  const handleProfileImport = (value: string) => {
    setData(value);

    // Split the data and create the profiles
    const profiles = [] as ProfileFormData[];
    value.split("\n").forEach((line) => {
      const profile = {
        phoneNumber: line,
        description: description,
        groupId: groupId,
        shopId: shopId,
        type: type,
        location: location,
      }
      profiles.push(profile);
    });

    // Allocate proxies to profiles
    profiles.map((profile, index) => {
      const proxyIndex = index % proxies.length;
      profile.proxyId = proxies[proxyIndex];
    })

    //
    setProfiles(profiles);
  }

  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Quick Add
        </div>
      </div>

      <div className="box-body">
        <div className="grid grid-cols-12 sm:gap-3 mb-4">

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="Type"
              options={typeOptions}
              defaultValue={typeOptions[0]}
              onChange={(value) => setType(value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="Group"
              options={groupOptions}
              onChange={(value) => setGroupId(value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="Shop"
              options={shopOptions}
              onChange={(value) => setShopId(value)}
              disabled={disabled}
            />
          </div>

          <div className="md:col-span-6 col-span-12">
            <USelect
              label="Location"
              options={locationOptions}
              onChange={(value) => setLocation(value)}
              disabled={disabled}
            />
          </div>

          <div className="col-span-12">
            <UMultipleSelect
              label="Proxy"
              options={proxyOptions}
              onChange={(value) => setProxies(value)}
              disabled={disabled}
            />
          </div>

          <div className="col-span-12">
            <label htmlFor="description" className="form-label">Description</label>
            <textarea
              name="description"
              className="form-control"
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              disabled={disabled}
            ></textarea>
          </div>

          <div className="col-span-12">
            <label htmlFor="text-area" className="form-label">Profiles</label>
            <textarea
              className="form-control"
              rows={6}
              value={data}
              onChange={(e) => handleProfileImport(e.target.value)}
              disabled={disabled}
            ></textarea>
          </div>

        </div>
      </div>

    </FullWidthLayout>
  )
}
