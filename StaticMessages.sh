#!/usr/bin/env bash

# The name of catalog we create (without the.pot extension), sourced from the scripty scripts
FILENAME="override-connect"

# Each module has its own texts, and all of them go to the same catalog. No text is in two modules.
function list_resource_folders
{
	ls -d src/main/res plugins/src/main/res core/*/src/main/res feature/*/src/main/res 2> /dev/null | while read -r res; do
		[ -f "$res/values/strings.xml" ] && echo "$res"
	done
}

function export_module_pot_file # The resources folder of the module, and the path of the pot file to create
{
	outdir=$(mktemp -d)
	ANSI_COLORS_DISABLED=1 a2po export --android "$1/" --gettext "$outdir"
	mv "$outdir/template.pot" "$2"
	rm -rf "$outdir"
}

function export_pot_file # First parameter will be the path of the pot file we have to create, includes $FILENAME
{
	potfile=$1
	potdir=$(mktemp -d)
	for res in $(list_resource_folders); do
		export_module_pot_file "$res" "$potdir/$(echo "$res" | tr '/' '-').pot"
	done
	msgcat --use-first -o "$potfile" "$potdir"/*.pot
	rm -rf "$potdir"
}

function import_module_po_files # The resources folder of the module, and the path with the .po files of the catalog
{
	res=$1
	modulepodir=$(mktemp -d)
	cp "$2"/*.po "$modulepodir"
	# Leaves only the messages of the module, which also does what some teams don't: merging their .po files
	# with the template (no-auto-merge).
	# Fuzzy messages are dropped first, so that missing or fuzzy string-array items fall back to
	# English instead of producing arrays with a different number of items than the original.
	template=$(mktemp --suffix=.pot)
	export_module_pot_file "$res" "$template"
	find "$modulepodir" -name '*.po' -exec sh -c 'msgattrib --no-obsolete --no-fuzzy -o "$1" "$1" && msgmerge --quiet --no-fuzzy-matching -o "$1" "$1" "$2"' sh {} "$template" \;
	rm -f "$template"
	# drop obsolete messages, as Babel cannot parse them -- see:
	# https://github.com/python-babel/babel/issues/206
	# https://github.com/python-babel/babel/issues/566
	find "$modulepodir" -name '*.po' -exec msgattrib --no-obsolete -o {} {} \;

	ANSI_COLORS_DISABLED=1 a2po import --ignore-fuzzy --android "$res/" --gettext "$modulepodir"
	a2po_exit_code=$?
	rm -rf "$modulepodir"
	echo "a2po import exit code for $res: $a2po_exit_code"
	# A language may have nothing translated in this module
	for xml in "$res"/values-*/strings.xml; do
		[ -f "$xml" ] && ! grep -q 'name=' "$xml" && rm "$xml"
	done
	# a2po also exits with 1 when it only prints warnings (e.g. about plurals), so we ignore that one
	[ $a2po_exit_code -eq 0 ] || [ $a2po_exit_code -eq 1 ]
}

function import_po_files # First parameter will be a path that will contain several .po files with the format LANG.po
{
	podir=$1
	# Android doesn't support languages with an @
	find "$podir" -type f -name "*@*.po" -delete
	# Return early if we got no .po files at all
	if ! ls "$podir"/*.po > /dev/null 2>&1; then
		echo "No .po files in $podir, not importing translations"
		return 1
	fi
	echo "Found .po files for: $(cd "$podir" && ls *.po | sed 's/\.po$//' | tr '\n' ' ')"
	# Delete all translations before importing, so that a language whose .po file was removed doesn't stay forever
	# Only language folders (e.g. values-ca, values-ast, values-pt-rBR), not values-land, values-v27...
	for xml in $(list_resource_folders | sed 's|$|/values-*/strings.xml|'); do
		[[ $xml =~ /values-[a-z]{2,3}(-r[A-Z]{2})?/strings\.xml$ ]] && rm "$xml"
	done
	for res in $(list_resource_folders); do
		if ! import_module_po_files "$res" "$podir"; then
			# Restore previous translations if a2po import failed, to not commit only the deletion
			echo "Restoring all previous translations with git checkout, because a2po import failed"
			git checkout -- $(list_resource_folders)
			return 1
		fi
	done
	removed=$(git ls-files --deleted -- $(list_resource_folders))
	echo "Translations removed because their .po file no longer exists: ${removed:-none}"
}
