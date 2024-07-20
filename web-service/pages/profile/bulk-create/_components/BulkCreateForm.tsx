import Accordion from "@/shared/layout-components/accordions/accordion";
import {Option} from "@/shared/layout-components/input/u-select";
import CreateForm, {ProfileFormData} from "@/pages/profile/create/_components/CreateForm";

interface BulkCreateFormProps {
  profiles: ProfileFormData[];
  disabled?: boolean;
  shopOptions: Option[];
  groupOptions: Option[];
  proxyOptions: Option[];
  typeOptions: Option[];
  locationOptions: Option[];
}

export default function BulkCreateForm({
                                         profiles,
                                         disabled,
                                         shopOptions,
                                         groupOptions,
                                         proxyOptions,
                                         typeOptions,
                                         locationOptions
                                       }: BulkCreateFormProps) {

  return (
    <div className="hs-accordion-group">
      {profiles.map((profile, index) => (
        <Accordion
          key={index}
          title={`${profile.phoneNumber}`}
        >
          <CreateForm
            data={profile}
            setData={() => {
            }}
            disabled={disabled}
            proxyOptions={proxyOptions}
            shopOptions={shopOptions}
            groupOptions={groupOptions}
            typeOptions={typeOptions}
            locationOptions={locationOptions}
          />
        </Accordion>
      ))}
    </div>
  )
}
