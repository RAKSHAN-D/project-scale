import { useRef, useState, type FormEvent, type RefObject } from 'react'
import { createColdItem, type ColdDataType } from '../../services/adminData'
import { parsePositiveId } from './AdminIdSearch'
import { coldDataSections } from './coldDataFields'

type Props = {
  dialog: RefObject<HTMLDialogElement | null>
  onCreated: (userId: number) => void
}

function AdminColdDataCreate({ dialog, onCreated }: Props) {
  const [type, setType] = useState<ColdDataType>('ADDRESS_RECORD')
  const [members, setMembers] = useState([0])
  const nextMember = useRef(1)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const section = coldDataSections.find((entry) => entry.type === type) ?? coldDataSections[0]

  function reset() {
    dialog.current?.querySelector('form')?.reset()
    setType('ADDRESS_RECORD')
    setMembers([0])
    setError('')
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (pending) return

    const data = new FormData(event.currentTarget)
    const userId = parsePositiveId(data.get('userId'))
    if (userId === null) {
      setError('Enter a valid user ID.')
      return
    }

    const readText = (name: string) => String(data.get(name) ?? '').trim()
    const payload: Record<string, unknown> = {}

    if (section.fields) {
      for (const { name } of section.fields) {
        const value = readText(name)
        if (!value) continue
        if (name === 'verified') payload[name] = value === 'true'
        else if (name === 'graduationYear') payload[name] = Number(value)
        else payload[name] = value
      }
      if (Object.keys(payload).length === 0) {
        setError(`Enter at least one ${section.title.toLowerCase()} detail.`)
        return
      }
    } else {
      const recordedMembers = members.map((key) => ({
        name: readText(`name:${key}`),
        relation: readText(`relation:${key}`),
        dependent: data.has(`dependent:${key}`),
      }))
      if (recordedMembers.some((member) => !member.name || !member.relation)) {
        setError('Enter a name and relationship for each listed member.')
        return
      }
      payload.members = recordedMembers
    }

    setPending(true)
    setError('')
    try {
      await createColdItem({ userId, type, payload })
      dialog.current?.close()
      onCreated(userId)
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : 'Could not create the cold data record.')
    } finally {
      setPending(false)
    }
  }

  return (
    <dialog
      ref={dialog}
      className="admin-dashboard__details admin-data__cold-create"
      aria-labelledby="create-cold-record-heading"
      onCancel={(event) => { if (pending) event.preventDefault() }}
      onClose={reset}
    >
      <h2 id="create-cold-record-heading">Add cold data</h2>
      <form className="admin-data__add-form" method="post" onSubmit={submit}>
        <fieldset className="admin-data__form-fields" disabled={pending}>
          <legend>Record</legend>
          <label>User ID<input name="userId" inputMode="numeric" required /></label>
          <label>
            Record type
            <select value={type} onChange={(event) => { setType(event.target.value as ColdDataType); setError('') }}>
              {coldDataSections.map(({ type: value, title }) => <option key={value} value={value}>{title}</option>)}
            </select>
          </label>
        </fieldset>

        {section.fields ? (
          <fieldset key={type} className="admin-data__form-fields" disabled={pending}>
            <legend>{section.title} details</legend>
            {section.fields.map(({ name, label }) => (
              <label key={name}>
                {label}
                {name === 'verified' ? (
                  <select name={name} defaultValue="">
                    <option value="">Not provided</option>
                    <option value="true">Verified</option>
                    <option value="false">Unverified</option>
                  </select>
                ) : name === 'graduationYear' ? (
                  <input name={name} type="number" min={1} max={9999} />
                ) : <input name={name} />}
              </label>
            ))}
          </fieldset>
        ) : (
          <>
            {members.map((key, index) => (
              <fieldset className="admin-data__form-fields" disabled={pending} key={key}>
                <legend>Family member {index + 1}</legend>
                <label>Name<input name={`name:${key}`} required /></label>
                <label>Relationship<input name={`relation:${key}`} required /></label>
                <label className="admin-data__checkbox"><input type="checkbox" name={`dependent:${key}`} />Dependent</label>
                <button className="admin-dashboard__pill" type="button" onClick={() => setMembers((list) => list.filter((member) => member !== key))}>Remove member</button>
              </fieldset>
            ))}
            <button className="admin-dashboard__pill" type="button" disabled={pending} onClick={() => {
              const key = nextMember.current++
              setMembers((list) => [...list, key])
            }}>Add family member</button>
          </>
        )}
        {error && <p role="alert">{error}</p>}
        <div className="admin-data__form-actions">
          <button className="admin-dashboard__pill" type="button" disabled={pending} onClick={() => dialog.current?.close()}>Cancel</button>
          <button className="admin-dashboard__pill" type="submit" disabled={pending}>{pending ? 'Creating…' : 'Create'}</button>
        </div>
      </form>
    </dialog>
  )
}

export default AdminColdDataCreate
