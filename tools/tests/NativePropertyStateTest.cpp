#include <cassert>
#include <string>

#include "ds_state.h"

int main() {
    ds::g_props["ro.test.empty"] = "";
    ds::g_props["ro.test.value"] = "15";
    ds::g_absent.insert("ro.test.absent");

    assert(ds::ClassifyProperty("ro.test.empty") == ds::PropertyPresence::VALUE);
    assert(ds::ClassifyProperty("ro.test.value") == ds::PropertyPresence::VALUE);
    assert(ds::ClassifyProperty("ro.test.absent") == ds::PropertyPresence::ABSENT);
    assert(ds::ClassifyProperty("ro.test.host") == ds::PropertyPresence::PASSTHROUGH);

    std::string value;
    assert(ds::LookupProperty("ro.test.empty", value) && value.empty());
    assert(!ds::LookupProperty("ro.test.absent", value));
    assert(!ds::LookupProperty("ro.test.host", value));
    return 0;
}
