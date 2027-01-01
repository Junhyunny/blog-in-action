import ms from 'ms'
import type { StringValue } from 'ms'

const timeout: StringValue = '2 days'
const result: number = ms(timeout)

console.log(result)
